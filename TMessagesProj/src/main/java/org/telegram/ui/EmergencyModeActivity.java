package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.EmergencyMode;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

import java.util.ArrayList;

/**
 * Ultra Emergency Mode settings. Currently a single toggle;
 * more kill-switches will be appended as additional CHECK items.
 */
public class EmergencyModeActivity extends BaseFragment {

    private final ArrayList<Integer> items = new ArrayList<>();

    private static final int CHECK = 1;
    private static final int SHADOW = 2;

    @Override
    public boolean onFragmentCreate() {
        reloadItems();
        return true;
    }

    private void reloadItems() {
        items.clear();
        items.add(CHECK);
        items.add(SHADOW);
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);

        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle(LocaleController.getString(R.string.EmergencyMode));
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        fragmentView = new FrameLayout(context);
        FrameLayout frameLayout = (FrameLayout) fragmentView;

        RecyclerListView listView = new RecyclerListView(context);
        listView.setVerticalScrollBarEnabled(false);
        listView.setAdapter(new ListAdapter(context));
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setGlowColor(Theme.getColor(Theme.key_windowBackgroundGray));
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView.setOnItemClickListener((view, position) -> {
            if (position < 0 || position >= items.size()) {
                return;
            }
            if (items.get(position) == CHECK) {
                boolean newValue = !EmergencyMode.isEnabled(EmergencyMode.FLAG_DISABLE_PROFILE_PHOTOS);
                EmergencyMode.setEnabled(EmergencyMode.FLAG_DISABLE_PROFILE_PHOTOS, newValue);
                if (view instanceof TextCheckCell) {
                    ((TextCheckCell) view).setChecked(newValue);
                }
                refresh();
            }
        });

        return frameLayout;
    }

    private void refresh() {
        getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
        getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
        getNotificationCenter().postNotificationName(NotificationCenter.reloadDialogPhotos);
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private final Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == CHECK;
        }

        @Override
        public int getItemViewType(int position) {
            int item = items.get(position);
            if (item == CHECK) {
                return CHECK;
            }
            return SHADOW;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            int viewType = holder.getItemViewType();
            if (viewType == CHECK) {
                TextCheckCell textCell = (TextCheckCell) holder.itemView;
                textCell.setCheckBoxIcon(0);
                textCell.setTextAndCheck(LocaleController.getString(R.string.EmergencyModeDisableProfilePhotos), EmergencyMode.isEnabled(EmergencyMode.FLAG_DISABLE_PROFILE_PHOTOS), false);
            } else if (viewType == SHADOW) {
                TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                cell.setText(LocaleController.getString(R.string.EmergencyModeDisableProfilePhotosInfo));
            }
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            switch (viewType) {
                case CHECK: {
                    TextCheckCell cell = new TextCheckCell(mContext);
                    cell.setBackground(Theme.getSelectorDrawable(false));
                    return new RecyclerListView.Holder(cell);
                }
                case SHADOW: {
                    TextInfoPrivacyCell cell = new TextInfoPrivacyCell(mContext);
                    return new RecyclerListView.Holder(cell);
                }
            }
            return null;
        }
    }
}
