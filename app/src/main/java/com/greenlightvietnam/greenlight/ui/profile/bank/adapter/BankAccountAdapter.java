package com.greenlightvietnam.greenlight.ui.profile.bank.adapter;

import static com.greenlightvietnam.greenlight.utils.ext.ImageExt.setImage;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.R;
import com.greenlightvietnam.greenlight.data.model.bank.UserBankModel;
import com.greenlightvietnam.greenlight.databinding.ItemBankAccountBinding;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class BankAccountAdapter extends ListAdapter<UserBankModel.Data, BankAccountAdapter.AdapterHolder> {
    private final boolean edit;
    private final boolean select;
    private int selectedPosition = -1;

    public BankAccountAdapter(boolean edit, boolean select) {
        this.edit = edit;
        this.select = select;
    }

    private void dispatch(int action, UserBankModel.Data item, int position) {
        if (getMOnAdapterListener() != null) {
            getMOnAdapterListener().onItemClick(action, item, position);
        }
    }

    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemBankAccountBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, UserBankModel.Data item, int position, int size) {
        if (item == null) return;
        ItemBankAccountBinding b = holder.binding;
        if (select) {
            b.viewBank.setStroke(ContextCompat.getColor(requireContextAdapter(),
                    selectedPosition == position ? R.color.colorPrimary : R.color.backgroundBtn));
        }
        b.btnRemoveUser.setVisibility(edit ? View.VISIBLE : View.GONE);
        b.tvNameAccBank.setText(item.bank_name + " " + item.formatBankAccount());
        b.tvNameNumberBank.setText(item.is_default ? item.bank_owner + " · Mặc định" : item.bank_owner);
        b.btnMakeDefault.setVisibility(edit && !item.is_default ? View.VISIBLE : View.GONE);
        b.btnMakeDefault.setOnClickListener(view -> dispatch(0, item, position));
        if (item.log.trim().isEmpty()) {
            b.imvBank.setImageResource(R.drawable.ic_link_bank);
        } else {
            setImage(requireContextAdapter(), b.imvBank, item.log);
        }
        b.viewBank.setOnClickListener(view -> {
            if (select) {
                selectedPosition = position;
                notifyDataSetChanged();
                dispatch(0, item, position);
            } else if (edit) {
                dispatch(0, item, position);
            }
        });
        b.btnRemoveUser.setOnClickListener(view -> dispatch(1, item, position));
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemBankAccountBinding binding;

        AdapterHolder(ItemBankAccountBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
