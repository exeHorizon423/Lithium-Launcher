package net.kdt.pojavlaunch.lithium;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/** Java Edition news from the public feed of the official Minecraft launcher. */
final class NewsFeed {
    private static final String HOST = "https://launchercontent.mojang.com";

    private static final class Item {
        String title, link, image;
        Bitmap bitmap;
    }

    private static List<Item> sCache;

    private static List<Item> load() throws Exception {
        if (sCache != null) return sCache;
        String text = new String(Net.download(HOST + "/news.json"), Charset.forName("UTF-8"));
        JSONArray entries = new JSONObject(text).getJSONArray("entries");
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < entries.length() && items.size() < 6; i++) {
            JSONObject entry = entries.getJSONObject(i);
            if (!entry.optString("category").contains("Java")) continue;
            Item item = new Item();
            item.title = entry.optString("title");
            item.link = entry.optString("readMoreLink");
            JSONObject image = entry.optJSONObject("playPageImage");
            item.image = image == null ? null : image.optString("url");
            items.add(item);
        }
        for (Item item : items) {
            if (item.image == null) continue;
            try {
                byte[] data = Net.download(HOST + item.image);
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 2;
                item.bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, options);
            } catch (Exception ignored) {}
        }
        if (!items.isEmpty()) sCache = items;
        return items;
    }

    static void bind(Fragment fragment, LinearLayout list, TextView status) {
        status.setVisibility(View.VISIBLE);
        status.setText(R.string.lithium_loading);
        Ui.<List<Item>>async(fragment, NewsFeed::load, (items, error) -> {
            if (error != null || items.isEmpty()) {
                status.setText(R.string.lithium_news_unavailable);
                return;
            }
            status.setVisibility(View.GONE);
            list.removeAllViews();
            for (Item item : items) {
                View card = LayoutInflater.from(list.getContext()).inflate(R.layout.lithium_news_card, list, false);
                ((TextView) card.findViewById(R.id.news_title)).setText(item.title);
                if (item.bitmap != null) ((ImageView) card.findViewById(R.id.news_image)).setImageBitmap(item.bitmap);
                if (item.link.startsWith("https://"))
                    card.setOnClickListener(v -> Tools.openURL(fragment.requireActivity(), item.link));
                list.addView(card);
            }
        });
    }
}
