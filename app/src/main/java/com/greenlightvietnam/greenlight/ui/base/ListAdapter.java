package com.greenlightvietnam.greenlight.ui.base;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public abstract class ListAdapter<T, H extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<H> {
    private final ArrayList<T> items = new ArrayList<>();
    private Context context;
    private RecyclerView recycler;
    private View emptyView;
    private ItemClick<T> click;
    private int placeholders;
    private int nextPage;
    private boolean more;
    private boolean loading;
    private IntConsumer pageLoader;

    public abstract H onCreateHolder(ViewGroup parent, int type);
    public abstract void onBindView(H holder, T item, int position, int size);

    public final ArrayList<T> getItems() { return items; }
    public final T getItems(int position) { return items.get(position); }
    public final Context requireContextAdapter() { return context; }
    public final void setCountItemTest(int count) { placeholders = count; }
    public final ItemClick<T> getMOnAdapterListener() { return click; }
    public final void setOnAdapterListener(ItemClick<T> listener) { click = listener; }

    public final void setRecyclerView(RecyclerView view, View empty, int orientation) {
        attach(view, empty, new LinearLayoutManager(view.getContext(), orientation, false));
    }

    public final void attach(RecyclerView view, View empty, RecyclerView.LayoutManager manager) {
        recycler = view;
        emptyView = empty;
        view.setLayoutManager(manager);
        view.setAdapter(this);
    }

    public final void setItems(List<? extends T> results, int page) {
        if (page <= 11) items.clear();
        if (results != null) items.addAll(results);
        more = results != null && !results.isEmpty() && page >= 10;
        nextPage = page;
        loading = false;
        if (emptyView != null) emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        if (recycler != null) recycler.setVisibility(emptyView != null && items.isEmpty() ? View.GONE : View.VISIBLE);
        notifyDataSetChanged();
    }

    public final void setLoadData(EditText ignored, IntConsumer load) {
        if (recycler == null) return;
        pageLoader = load;
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(@NonNull RecyclerView view, int dx, int dy) {
                boolean endReached = (dy > 0 && !view.canScrollVertically(1))
                        || (dx > 0 && !view.canScrollHorizontally(1));
                if (endReached && more && !loading) {
                    loading = true;
                    load.accept(nextPage);
                }
            }
        });
        reloadData();
    }

    public final void reloadData() {
        if (pageLoader != null) {
            more = false;
            pageLoader.accept(0);
        }
    }

    @NonNull @Override public final H onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        context = parent.getContext();
        return onCreateHolder(parent, type);
    }

    @Override public final void onBindViewHolder(@NonNull H holder, int position) {
        T item = items.isEmpty() ? null : items.get(position);
        if (click != null) holder.itemView.setOnClickListener(view -> {
            int index = holder.getAdapterPosition();
            if (index != RecyclerView.NO_POSITION && index < items.size()) {
                click.onItemClick(view.getId(), items.get(index), index);
            }
        });
        onBindView(holder, item, position, getItemCount());
    }

    @Override public int getItemCount() { return items.isEmpty() ? placeholders : items.size(); }

    @FunctionalInterface public interface ItemClick<T> {
        void onItemClick(int action, T item, int position);
    }
}
