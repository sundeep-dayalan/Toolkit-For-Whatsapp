package com.cradoapps.toolkit_for_whatsapp.Utils;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

import com.cradoapps.toolkit_for_whatsapp.activity.HomeActivity;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.google.android.play.core.review.testing.FakeReviewManager;
import com.google.android.play.core.tasks.Task;

public class InAppReviewManager {

    Context context;
    Activity activity;
    private ReviewManager manager;
    private ReviewInfo reviewInfo;
    public InAppReviewManager(Context context,Activity approachingActivity){
        this.context=context;
        this.activity=approachingActivity;
        manager = ReviewManagerFactory.create(context);
        //manager = new FakeReviewManager(context);
    }

    public void openInAppReviewScreen(){

        //Toast.makeText(context,"Preparing for review",Toast.LENGTH_SHORT).show();

        Task<ReviewInfo> request = manager.requestReviewFlow();
        request.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // We can get the ReviewInfo object
                reviewInfo= task.getResult();
                if(reviewInfo!=null){
                    Task<Void> flow = manager.launchReviewFlow(activity, reviewInfo);
                    flow.addOnCompleteListener(reviewTask -> {
                        // The flow has finished. The API does not indicate whether the user
                        // reviewed or not, or even whether the review dialog was shown. Thus, no
                        // matter the result, we continue our app flow.

                        if(reviewTask.isSuccessful()){
                            //Toast.makeText(context,"That's great! Thank you",Toast.LENGTH_SHORT).show();

                        }
                        else{
                            //Toast.makeText(context,"Not this time? Ok explore more",Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                else{
                    //Toast.makeText(context,"Something went wrong!",Toast.LENGTH_SHORT).show();
                }

            } else {
                //Toast.makeText(context,"Something went wrong! Try again later",Toast.LENGTH_SHORT).show();
            }
        });
    }

}
