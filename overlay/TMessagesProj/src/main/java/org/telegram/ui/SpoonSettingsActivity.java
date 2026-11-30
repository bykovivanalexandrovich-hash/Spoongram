package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.utils.settings.SpoonSettings;

/** Spoongram mod settings screen. */
public class SpoonSettingsActivity extends BaseFragment {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_CHECK = 1;
    private static final int TYPE_INFO = 2;

    private static final int ROW_PRIVACY_HEADER = 0;
    private static final int ROW_HIDE_TYPING = 1;
    private static final int ROW_PRIVACY_INFO = 2;
    private static final int ROW_CLEAN_HEADER = 3;
    private static final int ROW_HIDE_SPONSORED = 4;
    private static final int ROW_HIDE_PREMIUM = 5;
    private static final int ROW_HIDE_STARS = 6;
    private static final int ROW_CLEAN_INFO = 7;
    private static final int ROW_ABOUT = 8;
    private static final int ROW_COUNT = 9;

    private RecyclerListView listView;
    private ListAdapter adapter;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle(SpoonSettings.t("Spoongram settings", "Настройки Spoongram"));
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
        fragmentView = frameLayout;

        listView = new RecyclerListView(context);
        listView.setSectionsDrawBackground(true);
        listView.setSections();
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setVerticalScrollBarEnabled(false);
        listView.setAdapter(adapter = new ListAdapter(context));
        listView.setOnItemClickListener((view, position) -> onRowClicked(position));
        frameLayout.addView(listView, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT,
                LayoutHelper.MATCH_PARENT
        ));
        return fragmentView;
    }

    private static String keyForRow(int position) {
        switch (position) {
            case ROW_HIDE_TYPING:
                return SpoonSettings.HIDE_TYPING;
            case ROW_HIDE_SPONSORED:
                return SpoonSettings.HIDE_SPONSORED;
            case ROW_HIDE_PREMIUM:
                return SpoonSettings.HIDE_PREMIUM_ROWS;
            case ROW_HIDE_STARS:
                return SpoonSettings.HIDE_STARS_ROWS;
            default:
                return null;
        }
    }

    private void onRowClicked(int position) {
        String key = keyForRow(position);
        if (key == null) {
            return;
        }
        SpoonSettings.toggle(key);
        adapter.notifyItemChanged(position);
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private final Context context;

        private ListAdapter(Context context) {
            this.context = context;
        }

        @Override
        public int getItemCount() {
            return ROW_COUNT;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return getItemViewType(holder.getAdapterPosition()) == TYPE_CHECK;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            if (viewType == TYPE_HEADER) {
                view = new HeaderCell(context);
            } else if (viewType == TYPE_CHECK) {
                view = new TextCheckCell(context);
            } else {
                view = new TextInfoPrivacyCell(context);
            }
            view.setLayoutParams(new RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            ));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            int type = holder.getItemViewType();
            if (type == TYPE_HEADER) {
                HeaderCell cell = (HeaderCell) holder.itemView;
                if (position == ROW_PRIVACY_HEADER) {
                    cell.setText(SpoonSettings.t("Privacy", "Приватность"));
                } else {
                    cell.setText(SpoonSettings.t("Interface", "Интерфейс"));
                }
            } else if (type == TYPE_CHECK) {
                TextCheckCell cell = (TextCheckCell) holder.itemView;
                String key = keyForRow(position);
                boolean checked = key != null && SpoonSettings.get(key);
                String title;
                switch (position) {
                    case ROW_HIDE_TYPING:
                        title = SpoonSettings.t("Don't send \"typing…\" status", "Не отправлять статус «печатает…»");
                        break;
                    case ROW_HIDE_SPONSORED:
                        title = SpoonSettings.t("Hide sponsored messages", "Скрывать спонсорские сообщения");
                        break;
                    case ROW_HIDE_PREMIUM:
                        title = SpoonSettings.t("Hide Premium, Business and Gifts in Settings", "Скрыть Premium, Business и подарки в настройках");
                        break;
                    default:
                        title = SpoonSettings.t("Hide Stars and Gram in Settings", "Скрыть Stars и Gram в настройках");
                        break;
                }
                cell.setTextAndCheck(title, checked, position != ROW_HIDE_TYPING && position != ROW_HIDE_STARS);
            } else {
                TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                if (position == ROW_PRIVACY_INFO) {
                    cell.setText(SpoonSettings.t(
                            "Other people won't see that you are typing a message.",
                            "Собеседники не увидят, что ты набираешь сообщение."));
                } else if (position == ROW_CLEAN_INFO) {
                    cell.setText(SpoonSettings.t(
                            "Settings rows reappear after you turn the switch off and reopen Settings.",
                            "Пункты в настройках вернутся, если выключить переключатель и заново открыть настройки."));
                } else {
                    cell.setText("Spoongram " + BuildVars.BUILD_VERSION_STRING);
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == ROW_PRIVACY_HEADER || position == ROW_CLEAN_HEADER) {
                return TYPE_HEADER;
            }
            if (position == ROW_PRIVACY_INFO || position == ROW_CLEAN_INFO || position == ROW_ABOUT) {
                return TYPE_INFO;
            }
            return TYPE_CHECK;
        }
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }
}
