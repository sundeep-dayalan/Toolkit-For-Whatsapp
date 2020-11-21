package com.cradoapps.whatsapp_toolkit.activity.Broadcaster.DriveBackup;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.cradoapps.whatsapp_toolkit.Utils.AppNotice;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.About;
import com.google.api.services.drive.model.File;
import com.cradoapps.whatsapp_toolkit.Utils.Constants;
import com.cradoapps.whatsapp_toolkit.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.Broadcaster_Backup_BTM_FRGMNT;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.Broadcaster_JSON;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.DraggableGrid.Broadcaster_ViewFiles;
import com.cradoapps.whatsapp_toolkit.activity.Broadcaster.DraggableGrid.DraggableGridExampleFragment;
import com.cradoapps.whatsapp_toolkit.activity.CrashReport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

//import org.apache.http.HttpResponse;

public class DriveServiceHelper {
    private final Executor mExecutor = Executors.newSingleThreadExecutor();
    private Drive mDriveService;
    String broadcastRootFolderId;
    String currentBroadcastFolderId;
    String broadcastId;
    JSONArray uploadFilePaths = new JSONArray();
    JSONArray removeFilePaths = new JSONArray();
    Context context;
    DriveData mDriveData;
    int totalFilesToUpload;

    public DriveServiceHelper(Drive mDriveService, Context context) {
        this.mDriveService = mDriveService;
        this.context = context;
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
    }

//    public DriveServiceHelper(){
//
//    }

    public Task<String> uploadFile(String parentId, String filePath) {
        return Tasks.call(mExecutor, () -> {
            File myFile = null;
            try {
                System.out.println("Uploading:123:" + parentId);
                File fileMetaData = new File();
                fileMetaData.setName(filePath.substring(filePath.lastIndexOf("/") + 1));
                fileMetaData.setParents(Collections.singletonList(parentId));
//            fileMetaData.setParents(Collections.singletonList(parentId));
                java.io.File file = new java.io.File(filePath);
                System.out.println("Uploading:5:" + filePath);
                FileContent mediaContent = new FileContent("application/octet-stream", file);
                System.out.println("Uploading:6");

//            Drive.Builder
                try {

                    About about = mDriveService.about().get().setFields("storageQuota").execute();
                    about.getStorageQuota().getLimit();
                    System.out.println("Storage Limit:" + about.getStorageQuota().getLimit());
                    System.out.println("Storage Usage:" + about.getStorageQuota().getUsage());
                    //                myFile=mDriveService.files().create(fileMetaData,mediaContent).setFields("id, parents").execute();
                    myFile = mDriveService.files().create(fileMetaData, mediaContent).execute();
                    System.out.println("id:" + myFile.getId());
                    //                myFile.execute();
                } catch (GoogleJsonResponseException e) {

                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    System.out.println("Message: " + e.getDetails().getMessage().toString());

                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            if(e.getDetails().getMessage().contains("exceeded") && e.getDetails().getMessage().contains("storage")){
                                Toast.makeText(context,"Your Google Drive is running out-of-storage. " +
                                        "Free up some space and try again later",Toast.LENGTH_LONG).show();



                            }
                            else{
                                Toast.makeText(context,
                                        "Something went wrong. Try again later",Toast.LENGTH_LONG).show();




                            }
                        }
                    });
                    //handle storage issues

//                    Handler  mHandler = new Handler(Looper.getMainLooper()) {
//                        @Override
//                        public void handleMessage(Message message) {
//                            new AppNotice(context).showAutoLogoutPopup();
//                        }
//                    };



                 /*   {
                        "code": 403,
                            "errors": [
                        {
                            "domain": "global",
                                "message": "The user's Drive storage quota has been exceeded.",
                                "reason": "storageQuotaExceeded"
                        }
          ],
                        "message": "The user's Drive storage quota has been exceeded."
                    }*/

                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    e.printStackTrace();
                }

                if (myFile == null) {
                    throw new IOException("Not null when requesting file creation");
                }
                // System.out.println("Uploading:7");


            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();
            }

            return myFile.getId();
        });
    }


    public Task<String> uploadFolder(String parentId, String folderName) {

        return Tasks.call(mExecutor, () -> {
            File fileMetadata = new File();
            fileMetadata.setName(folderName);

            fileMetadata.setMimeType("application/vnd.google-apps.folder");

            System.out.println("ID:" + parentId);
            if (parentId != null) {
                System.out.println("inID:" + parentId);
                fileMetadata.setParents(Collections.singletonList(parentId));
            }

            File file = null;
            try {
                file = mDriveService.files().create(fileMetadata)
                        .setFields("id")
                        .execute();
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();
            }

            System.out.println("FileId:" + file.getId());

            return file.getId();
        });


    }


    void backupFiles(String broadcastId) {
        this.broadcastId = broadcastId;
        try {
            broadcastRootFolderId = Broadcaster_JSON.getBroadCastRootInDrive();
//            task.execute(broadcastRootFolderId);
            checkIfFolderExists(broadcastRootFolderId);
            System.out.println("outside root if");
            if (broadcastRootFolderId.equals("null")) {
                createRootFolderInDrive();
            } else {
                //Check broadcaster exists

                driveFolderExistsTask(broadcastRootFolderId).addOnSuccessListener(new OnSuccessListener<Boolean>() {
                    @Override
                    public void onSuccess(Boolean folderIdExists) {
                        if (folderIdExists) {
                            checkBroadcasterFolderIdAndUpload();
                        } else {
                            createRootFolderInDrive();
                        }
                        System.out.println("FolderIdExists:" + folderIdExists);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                        e.printStackTrace();

                        Toast.makeText(context, "Cannot connect to Google Drive!", Toast.LENGTH_LONG).show();
                    }
                });


//                checkBroadcasterFolderIdAndUpload();
                System.out.println("bid:" + broadcastId);
            }
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
    }


    void createRootFolderInDrive() {

//        progressDialog.show();

        uploadFolder(null, Constants.BROADCASTER_BACKUP_ROOT_FOLDER_IN_DRIVE).addOnSuccessListener(new OnSuccessListener<String>() {
            @Override
            public void onSuccess(String folderId) {
//                progressDialog.dismiss();
                //Toast.makeText(context,"Uploaded successfully",Toast.LENGTH_LONG).show();
                System.out.println("BroadcasterId123:" + folderId);
//                filesArray.remove(0);
                broadcastRootFolderId = folderId;
                try {
                    Broadcaster_JSON.writeBroadcastRootFolderId(folderId);
                } catch (JSONException | IOException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    e.printStackTrace();
                }
                try {
                    createBroadcastFolderInDrive(folderId, broadcastId);
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    e.printStackTrace();
                }
//                performFileUpload();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                e.printStackTrace();
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
//                progressDialog.dismiss();
                Toast.makeText(context, "Cannot connect to drive", Toast.LENGTH_LONG).show();
            }
        });
    }


    void createBroadcastFolderInDrive(String parentFolderId, String broadcastId) {
        ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setTitle("Uploading to google drive");
        progressDialog.setMessage("Please wait");
//        progressDialog.show();
        String broadcastName = Broadcaster_JSON.getBroadcastName(broadcastId);
        uploadFolder(parentFolderId, broadcastName).addOnSuccessListener(new OnSuccessListener<String>() {
            @Override
            public void onSuccess(String folderId) {
//                progressDialog.dismiss();
                //Toast.makeText(context,"Uploaded successfully",Toast.LENGTH_LONG).show();
                System.out.println("BroadcasterFolderId:" + folderId + "  " + broadcastId);
//                filesArray.remove(0);
                currentBroadcastFolderId = folderId;
                try {
                    Broadcaster_JSON.writeBroadcasterFolderId(broadcastId, folderId);
                    prepareDataForFileUpload();
                } catch (JSONException | IOException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    e.printStackTrace();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();
//                progressDialog.dismiss();
                Toast.makeText(context, "Cannot connect to drive", Toast.LENGTH_LONG).show();
            }
        });
    }


    void performFileUpload() {
        System.out.println("uploadFilePaths:" + uploadFilePaths);

        if (uploadFilePaths.length() != 0) {
            JSONObject fileObj = new JSONObject();
            String filePath = null;
            int index = -1;
            try {
                fileObj = uploadFilePaths.getJSONObject(0);
                filePath = fileObj.getString("path");
                index = fileObj.getInt("index");
            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();
            }
            uploadFile(filePath, index);
        } else {
            ArrayList<Integer> removeFilePathIndex = new ArrayList<Integer>();
            for (int i = 0; i < removeFilePaths.length(); i++) {
                try {
                    JSONObject removeObject = removeFilePaths.getJSONObject(i);
                    int removeIndex = removeObject.getInt("index");
                    removeFilePathIndex.add(removeIndex);
                } catch (JSONException e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    e.printStackTrace();
                }
            }
            Comparator c = Collections.reverseOrder();
            Collections.sort(removeFilePathIndex, c);

            Broadcaster_JSON.removeFilesFromBackup(broadcastId, removeFilePathIndex);

            //chnage as uptodate status
            try {
                Broadcaster_JSON.updateBackupStatus(broadcastId, Constants.BROADCASTER_UPTODATE_STATUS);

                Constants.isCurrentlyUploading = false;


                if (Broadcaster_ViewFiles.BROADCASTER_ID.equals(Constants.CURRENTLY_UPLOADING_BROADCASTERID)) {

                    System.out.println("broadcastId: " + broadcastId);
                    System.out.println("CURRENTLY_UPLOADING_BROADCASTERID: " + Constants.CURRENTLY_UPLOADING_BROADCASTERID);

                    DraggableGridExampleFragment.updateDriveStatus();
                    Broadcaster_Backup_BTM_FRGMNT.updateState();
                }

            } catch (JSONException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();
            }

        }
    }


    void uploadFile(String filePath, int fileIndexInJson) {

        System.out.println("Uploading to google drive:" + filePath);
//        filePath= Environment.getExternalStorageDirectory()+"/Pictures/1591813045841.jpg";
        System.out.println("currentBroadcastFolderId" + currentBroadcastFolderId);
        uploadFile(currentBroadcastFolderId, filePath).addOnSuccessListener(new OnSuccessListener<String>() {
            @Override
            public void onSuccess(String s) {
//                progressDialog.dismiss();
                //Toast.makeText(context,"Uploaded successfully",Toast.LENGTH_LONG).show();
                try {
                    System.out.println("SID:" + s);
                    Broadcaster_JSON.updateUploadFileToTrue(broadcastId, fileIndexInJson);
                    uploadFilePaths.remove(0);
                    mDriveData.sendUploadedDetails(totalFilesToUpload - uploadFilePaths.length(), totalFilesToUpload);

                    if (!Constants.isUploadCancelled) {
                        performFileUpload();
                    }
                } catch (Exception e) {
                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    e.printStackTrace();
                }

            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                e.printStackTrace();
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
//                progressDialog.dismiss();
                Toast.makeText(context, "Something went wrong!", Toast.LENGTH_LONG).show();
            }
        });
    }


    public interface DriveData {
//        void onGridClick(int position);

        void sendUploadedDetails(int uploadedFiles, int totalFiles);
    }

    public void setDriveDataInterface(DriveData driveData) {
        this.mDriveData = driveData;
    }


    public boolean validFileId(String id) {
        try {
            File f = mDriveService.files().get(id).execute();

//            f.
            return !f.getTrashed();
        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
            System.out.println("bad id: " + id);
        }
        return false;
    }

    void prepareDataForFileUpload() {
        JSONObject filePathsJSON = null;
        try {
            filePathsJSON = Broadcaster_JSON.getBackupFiles(broadcastId);
            uploadFilePaths = filePathsJSON.getJSONArray("backupPaths");
            removeFilePaths = filePathsJSON.getJSONArray("removePaths");

        } catch (JSONException | IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
        totalFilesToUpload = uploadFilePaths.length();
        mDriveData.sendUploadedDetails(totalFilesToUpload - uploadFilePaths.length(), totalFilesToUpload);
        performFileUpload();
    }


    AsyncTask<String, Integer, Void> task = new AsyncTask<String, Integer, Void>() {
        @Override
        protected Void doInBackground(String... params) {
            try {
                String id = params[0];
                File f = mDriveService.files().get(id)
                        .setFields("trashed")
                        .execute();
                System.out.println(f.get("trashed"));
                System.out.println("Trashed::" + f);
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();
                System.out.println("bad id: ");
            }

//            return false;
            System.out.println("Trashed:" + false);
            return null;
        }

        @Override
        protected void onPostExecute(Void token) {
//            Log.i("TAG", "Access token retrieved:" + token);
        }

    };


    Task<Boolean> driveFolderExistsTask(String folderId) {
        return Tasks.call(mExecutor, () -> {

            Boolean trashed;
            try {
                File f = mDriveService.files().get(folderId)
                        .setFields("trashed")
                        .execute();
                System.out.println(f.get("trashed"));
                trashed = (Boolean) f.get("trashed");
            } catch (IOException e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                System.out.println(e);
                trashed = true;
            }
            return !trashed;
        });
    }

    void checkIfFolderExists(String folderId) {
        driveFolderExistsTask(folderId).addOnSuccessListener(new OnSuccessListener<Boolean>() {
            @Override
            public void onSuccess(Boolean folderIdExists) {
//                progressDialog.dismiss();
//                return folderIdExists;
                System.out.println("FolderIdExists:" + folderIdExists);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                e.printStackTrace();

                Toast.makeText(context, "Cannot connect to drive", Toast.LENGTH_LONG).show();
            }
        });
    }


    void checkBroadcasterFolderIdAndUpload() {
        String broadCastDriveFolderId = null;
        try {
            broadCastDriveFolderId = Broadcaster_JSON.getBroadCastDriveFolderId(broadcastId);
        } catch (JSONException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, context);
            e.printStackTrace();
        }
        System.out.println(broadCastDriveFolderId);
        currentBroadcastFolderId = broadCastDriveFolderId;
        if (broadCastDriveFolderId == null) {
            System.out.println("inside" + broadCastDriveFolderId);
            createBroadcastFolderInDrive(broadcastRootFolderId, broadcastId);
        } else {

            driveFolderExistsTask(currentBroadcastFolderId).addOnSuccessListener(new OnSuccessListener<Boolean>() {
                @Override
                public void onSuccess(Boolean folderIdExists) {

                    if (folderIdExists) {
                        prepareDataForFileUpload();
                    } else {
                        createBroadcastFolderInDrive(broadcastRootFolderId, broadcastId);
                    }

                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    e.printStackTrace();

                    CrashReport.convertAndWriteExceptionToCrashReport(e, context);
                    Toast.makeText(context, "Cannot connect to drive", Toast.LENGTH_LONG).show();
                }
            });


        }
    }

}
