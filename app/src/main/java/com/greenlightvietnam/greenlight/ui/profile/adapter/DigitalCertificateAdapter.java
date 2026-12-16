package com.greenlightvietnam.greenlight.ui.profile.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.greenlightvietnam.greenlight.data.model.request.CertificationRequestModel;
import com.greenlightvietnam.greenlight.databinding.ItemDigitalCertificateBinding;
import com.greenlightvietnam.greenlight.ui.tree.tree_details.CertificatePreview;
import com.greenlightvietnam.greenlight.ui.base.ListAdapter;

public final class DigitalCertificateAdapter extends ListAdapter<CertificationRequestModel.Data, DigitalCertificateAdapter.AdapterHolder> {
    @Override
    public AdapterHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new AdapterHolder(ItemDigitalCertificateBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindView(AdapterHolder holder, CertificationRequestModel.Data item, int position, int size) {
        if (item == null) return;
        ItemDigitalCertificateBinding b = holder.binding;
        b.tvProjectName.setText(item.nameFile);
        CertificatePreview.load(b.certificatePreview, item.image);
        b.btnViewCertificate.setOnClickListener(view -> getMOnAdapterListener().onItemClick(1, item, position));
    }

    public static final class AdapterHolder extends RecyclerView.ViewHolder {
        public final ItemDigitalCertificateBinding binding;

        AdapterHolder(ItemDigitalCertificateBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
