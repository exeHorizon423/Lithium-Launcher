package com.kdt.mcgui;

import android.content.*;
import android.util.*;
import android.graphics.*;
import android.widget.EditText;

public class MineEditText extends androidx.appcompat.widget.AppCompatEditText {
	public MineEditText(Context ctx) {
		super(ctx);
		init();
	}

	public MineEditText(Context ctx, AttributeSet attrs) {
		super(ctx, attrs);
		init();
	}

	public void init() {
		setBackgroundResource(net.kdt.pojavlaunch.R.drawable.lithium_field);
		int pad = (int) (10 * getResources().getDisplayMetrics().density);
		setPadding(pad, pad, pad, pad);
	}
}
