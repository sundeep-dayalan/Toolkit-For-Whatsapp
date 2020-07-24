package com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.adapter;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.LinearLayout;

import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Insta_Downloader;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.dummy;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.fragments.StoriesOverview;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.OverviewDialog;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.utils.ToastUtils;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.utils.ZoomstaUtil;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.view.BoldTextView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.Stories.view.RegularTextView;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.constants.GlobalConstant;
import com.sundeep.Rado_Whatsapp_Toolkit.Addons.InstaDownloader.models.UserObject;
import com.sundeep.Rado_Whatsapp_Toolkit.BuildConfig;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class StoriesListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Filterable {
    private static final String TAG = "StoriesListAdapter";
    private Activity context;
    private List<UserObject> userObjects;
    private OverviewDialog overviewDialog;
    private FragmentManager fm;
    private int count, prof;
    private List<Object> mDisplayedValues;

    private boolean showFav = true;// Values to be displayed


    public StoriesListAdapter(Activity context, boolean showFav) {
        this.userObjects = new ArrayList<>();
        this.mDisplayedValues = new ArrayList<>();
        this.context = context;
        this.showFav = showFav;
    }

    public void setUserObjects(List<UserObject> list, List<Object> objectList) {
        userObjects.clear();
        userObjects.addAll(list);
        mDisplayedValues.clear();
        mDisplayedValues.addAll(objectList);
        notifyDataSetChanged();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {

        switch (viewType) {
            case GlobalConstant.CONTENT_TYPE:
                View dataLayoutView = LayoutInflater.from(viewGroup.getContext()).inflate(
                        R.layout.story_list_object, viewGroup, false);
                return new StoriesListHolder(dataLayoutView);
            case GlobalConstant.AD_TYPE:
                // fall through
            default:
//                View nativeExpressLayoutView = LayoutInflater.from(
//                        viewGroup.getContext()).inflate(R.layout.item_native_ad_list,
//                        viewGroup, false);
                return null;
        }



    }

    @SuppressLint("StaticFieldLeak")
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder1, final int position) {


        int viewType = getItemViewType(position);

        // Binding data based on View Type
        switch (viewType) {
            case GlobalConstant.CONTENT_TYPE:


//        if(showFav)holder.favourite.setVisibility(View.VISIBLE);
//        else holder.favourite.setVisibility(View.GONE);
                StoriesListHolder holder = (StoriesListHolder) holder1;
                final UserObject object = (UserObject) mDisplayedValues.get(position);

                fm = ((Insta_Downloader) context).getSupportFragmentManager();
//
//                if (context instanceof MainActivity)
//                    fm = ((dummy) context).getSupportFragmentManager();
//                else
//                    fm = ((dummy) context).getSupportFragmentManager();


                holder.storyObject.setVisibility(View.VISIBLE);

                holder.realName.setText(object.getRealName());
                holder.userName.setText(object.getUserName());
                if (object.getFaved()) {
                    if (ZoomstaUtil.containsUser(context, object.getUserId())) {
                        setFullAnimation(holder);
                    } else {
                       // startFalseCheckAnimation(holder);
                        object.setFaved(false);
                    }
                } else {
                    //startFalseCheckAnimation(holder);
                }
                Glide.with(context).load(object.getImage()).thumbnail(0.2f).into(holder.userIcon);

                //holder.favourite.setVisibility(View.GONE);


                holder.userIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        prof = ZoomstaUtil.getIntegerPreference(context, "profCount");

                        overviewDialog = new OverviewDialog(context, object);
                        overviewDialog.show();
                    }
                });

                holder.storyObject.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        count = ZoomstaUtil.getIntegerPreference(context, "clickCount");


                        if (BuildConfig.DEBUG)
                            Log.d(object.getUserName() + "userId", object.getUserId());

                        StoriesOverview overview = new StoriesOverview();
                        Bundle args = new Bundle();
                        args.putString("username", object.getUserName());
                        args.putString("user_id", object.getUserId());
                        overview.setArguments(args);
                        overview.show(fm, "Story Overview");


                    }
                });

//                holder.favourite.setOnClickListener(v -> {
//                    if (!object.getFaved()) {
//                        ZoomstaUtil.addFaveUser(context, object.getUserId());
//
//                        object.setFaved(true);
//                        ZoomstaUtil.appendExistingFavList(context, object);
//                        setFullAnimation(holder);
//                        ToastUtils.SuccessToast(context, object.getUserName() + " added to favourites");
//
//                    } else {
//                        object.setFaved(false);
//                        ZoomstaUtil.removeFaveUser(context, object.getUserId());
//                        ZoomstaUtil.removeFav(context, object);
//
//                        setZeroAnimation(holder);
//                        ToastUtils.SuccessToast(context, object.getUserName() + " removed from favourites");
//                    }
//                });

                break;
            case GlobalConstant.AD_TYPE:


        }


    }

//    private void populateNativeAdView(UnifiedNativeAd nativeAd,
//                                      UnifiedNativeAdView adView) {
//        // Some assets are guaranteed to be in every UnifiedNativeAd.
//        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
//        ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
//
//        // These assets aren't guaranteed to be in every UnifiedNativeAd, so it's important to
//        // check before trying to display them.
//        NativeAd.Image icon = nativeAd.getIcon();
//
//        if (icon == null) {
//            adView.getIconView().setVisibility(View.INVISIBLE);
//        } else {
//            ((ImageView) adView.getIconView()).setImageDrawable(icon.getDrawable());
//            adView.getIconView().setVisibility(View.VISIBLE);
//        }
//
//
//        // Assign native ad object to the native view.
//        adView.setNativeAd(nativeAd);
//    }


    @Override
    public int getItemCount() {
        return mDisplayedValues.size();
    }


    @Override
    public Filter getFilter() {
        Filter filter = new Filter() {

            @SuppressWarnings("unchecked")
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {

                mDisplayedValues = (List<Object>) results.values; // has the filtered values
                notifyDataSetChanged();  // notifies the data with new filtered values
            }

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();        // Holds the results of a filtering operation in values
                List<UserObject> FilteredArrList = new ArrayList<UserObject>();

//                if (userObjects == null) {
//                    userObjects = new ArrayList<UserObject>(mDisplayedValues); // saves the original data in mOriginalValues
//                }

                /********
                 *
                 *  If constraint(CharSequence that is received) is null returns the mOriginalValues(Original) values
                 *  else does the Filtering and returns FilteredArrList(Filtered)
                 *
                 ********/
                if (constraint == null || constraint.length() == 0) {

                    // set the Original result to return
                    results.count = userObjects.size();
                    results.values = userObjects;
                } else {
                    constraint = constraint.toString().toLowerCase();
                    for (int i = 0; i < userObjects.size(); i++) {
                        String data = userObjects.get(i).getUserName();
                        if (data.toLowerCase().startsWith(constraint.toString())) {
                            UserObject userObject = new UserObject();
                            userObject.setFaved(userObjects.get(i).getFaved());
                            userObject.setBitmap(userObjects.get(i).getBitmap());
                            userObject.setImage(userObjects.get(i).getImage());
                            userObject.setRealName(userObjects.get(i).getRealName());
                            userObject.setUserName(userObjects.get(i).getUserName());
                            userObject.setUserId(userObjects.get(i).getUserId());
                            FilteredArrList.add(userObject
                            );
                        } else if (userObjects.get(i).getRealName().toLowerCase().startsWith(constraint.toString())) {
                            UserObject userObject = new UserObject();
                            userObject.setFaved(userObjects.get(i).getFaved());
                            userObject.setBitmap(userObjects.get(i).getBitmap());
                            userObject.setImage(userObjects.get(i).getImage());
                            userObject.setRealName(userObjects.get(i).getRealName());
                            userObject.setUserName(userObjects.get(i).getUserName());
                            userObject.setUserId(userObjects.get(i).getUserId());
                            FilteredArrList.add(userObject
                            );
                        }
                    }
                    // set the Filtered result to return
                    results.count = FilteredArrList.size();
                    results.values = FilteredArrList;
                }
                return results;
            }
        };
        return filter;
    }

    private void setFullAnimation(StoriesListHolder holder) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f).setDuration(500);
        animator.addUpdateListener(valueAnimator -> {
            //holder.favourite.setProgress((Float) valueAnimator.getAnimatedValue());

        });

//        if (holder.favourite.getProgress() == 0f) {
//            animator.start();
//        } else {
////            holder.favourite.setProgress(0f);
//        }
    }

    private void setZeroAnimation(StoriesListHolder holder) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f).setDuration(500);
        animator.addUpdateListener(valueAnimator -> {
           // holder.favourite.setProgress((Float) valueAnimator.getAnimatedValue());

        });

//        if (holder.favourite.getProgress() == 0f) {
////            animator.start();
//        } else {
//            holder.favourite.setProgress(0f);
//        }
    }


    public class StoriesListHolder extends RecyclerView.ViewHolder {
        private CircleImageView userIcon;
        private BoldTextView userName;
        private RegularTextView realName;
        private LinearLayout storyObject;
        private LottieAnimationView favourite;

        public StoriesListHolder(View view) {
            super(view);

            userIcon = view.findViewById(R.id.story_icon);
            userName = view.findViewById(R.id.user_name);
            realName = view.findViewById(R.id.real_name);
            storyObject = view.findViewById(R.id.story_object);
            //favourite = view.findViewById(R.id.favourite);

        }
    }

    @Override
    public int getItemViewType(int position) {
        // Logic for returning view type based on spaceBetweenAds variable
        // Here if remainder after dividing the position with (spaceBetweenAds + 1) comes equal to spaceBetweenAds,
        // then return NATIVE_EXPRESS_AD_VIEW_TYPE otherwise DATA_VIEW_TYPE
        // By the logic defined below, an ad unit will be showed after every spaceBetweenAds numbers of data items
        return mDisplayedValues.get(position) instanceof UserObject ? GlobalConstant.CONTENT_TYPE : GlobalConstant.AD_TYPE;
    }


    private void startFalseCheckAnimation(StoriesListHolder holder) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f).setDuration(500);
        animator.addUpdateListener(valueAnimator -> {
           // holder.favourite.setProgress((Float) valueAnimator.getAnimatedValue());

        });


        //holder.favourite.setProgress(0f);

    }
}