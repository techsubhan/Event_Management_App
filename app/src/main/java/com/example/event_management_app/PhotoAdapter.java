package com.example.event_management_app;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Shows event photos side by side. Swipe left/right to see all photos.
// A photo value starting with "res:" is a built-in photo,
// anything else is a photo picked from the gallery.
public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoHolder> {

    private final Context context;
    private final List<String> photos;

    public PhotoAdapter(Context context, List<String> photos) {
        this.context = context;
        this.photos = photos;
    }

    @NonNull
    @Override
    public PhotoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_photo, parent, false);
        return new PhotoHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoHolder holder, int position) {
        String photo = photos.get(position);
        if (photo.startsWith("res:")) {
            holder.imgPhoto.setImageResource(Integer.parseInt(photo.substring(4)));
        } else {
            ImageHelper.load(holder.imgPhoto, photo, R.drawable.photo_neon_nights);
        }
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    static class PhotoHolder extends RecyclerView.ViewHolder {
        ImageView imgPhoto;

        PhotoHolder(View itemView) {
            super(itemView);
            imgPhoto = itemView.findViewById(R.id.imgPhoto);
        }
    }
}
