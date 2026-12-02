package com.liskovsoft.smartyoutubetv2.tv.ytstyle;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.os.Build.VERSION;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * YT Style: makes SmartTube video cards look like the official YouTube TV app.<br/>
 * Only active when the resource {@code ytstyle_enabled} is true (set by the "styt" flavor).<br/>
 * Hooked from {@code VideoCardPresenter.updateCardBackgroundColor()} (one call).
 */
public final class YtStyle {
    private static Boolean sEnabled;

    private YtStyle() {
    }

    public static boolean isEnabled(Context context) {
        if (sEnabled == null) {
            sEnabled = context != null && context.getResources().getBoolean(R.bool.ytstyle_enabled);
        }

        return sEnabled;
    }

    /**
     * Styles a video card. Called every time the card is created or its selection changes.
     * @return true if YT Style handled the card (the caller should skip its own coloring)
     */
    public static boolean styleVideoCard(View card, boolean selected) {
        if (card == null || !isEnabled(card.getContext())) {
            return false;
        }

        if (card.getTag(R.id.ytstyle_card_tag) == null) {
            setupCard(card);
            card.setTag(R.id.ytstyle_card_tag, Boolean.TRUE);
        }

        // White rounded outline around the thumbnail of the focused card
        View image = card.findViewById(R.id.main_image_wrapper);
        if (image != null && VERSION.SDK_INT >= 23) {
            image.setForeground(selected ? ContextCompat.getDrawable(card.getContext(), R.drawable.ytstyle_card_focus_ring) : null);
        }

        return true;
    }

    private static void setupCard(View card) {
        Context context = card.getContext();

        // No colored box behind the card: text sits on the page background like on YouTube
        card.setBackgroundColor(Color.TRANSPARENT);

        View infoField = card.findViewById(R.id.info_field);
        if (infoField != null) {
            infoField.setBackgroundColor(Color.TRANSPARENT);
            int top = context.getResources().getDimensionPixelSize(R.dimen.ytstyle_card_text_top_padding);
            infoField.setPadding(0, top, infoField.getPaddingRight(), infoField.getPaddingBottom());
        }

        TextView title = card.findViewById(R.id.title_text);
        if (title != null) {
            title.setTextColor(ContextCompat.getColor(context, R.color.ytstyle_text_primary));
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        TextView content = card.findViewById(R.id.content_text);
        if (content != null) {
            content.setTextColor(ContextCompat.getColor(context, R.color.ytstyle_text_secondary));
        }

        if (VERSION.SDK_INT >= 21) {
            // Rounded thumbnail (all 4 corners)
            View image = card.findViewById(R.id.main_image_wrapper);
            if (image != null) {
                roundCorners(image, context.getResources().getDimensionPixelSize(R.dimen.ytstyle_thumb_corner_radius));
            }

            // Rounded duration badge, a bit away from the thumbnail edge
            View badge = card.findViewById(R.id.extra_text_badge);
            if (badge != null) {
                roundCorners(badge, context.getResources().getDimensionPixelSize(R.dimen.ytstyle_badge_corner_radius));
                ViewGroup.LayoutParams params = badge.getLayoutParams();
                if (params instanceof ViewGroup.MarginLayoutParams) {
                    int margin = context.getResources().getDimensionPixelSize(R.dimen.ytstyle_badge_margin);
                    ViewGroup.MarginLayoutParams marginParams = (ViewGroup.MarginLayoutParams) params;
                    marginParams.setMarginEnd(margin);
                    marginParams.bottomMargin = margin;
                    badge.setLayoutParams(marginParams);
                }
            }
        }
    }

    @RequiresApi(21)
    private static void roundCorners(View view, int radiusPx) {
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
            }
        });
        view.setClipToOutline(true);
    }
}
