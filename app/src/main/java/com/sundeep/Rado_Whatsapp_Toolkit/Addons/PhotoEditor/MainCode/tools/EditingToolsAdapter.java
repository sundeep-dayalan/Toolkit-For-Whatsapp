package com.sundeep.Rado_Whatsapp_Toolkit.Addons.PhotoEditor.MainCode.tools;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sundeep.Rado_Whatsapp_Toolkit.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.sundeep.Rado_Whatsapp_Toolkit.Listeners.ErrorHandlerListener;
import com.sundeep.Rado_Whatsapp_Toolkit.R;

import java.util.ArrayList;
import java.util.List;

/**
 * @author <a href="https://github.com/burhanrashid52">Burhanuddin Rashid</a>
 * @version 0.1.2
 * @since 5/23/2018
 */
public class EditingToolsAdapter extends RecyclerView.Adapter<EditingToolsAdapter.ViewHolder> {

    private List<ToolModel> mToolList = new ArrayList<>();
    private OnItemSelected mOnItemSelected;

    Context context;

    public EditingToolsAdapter(OnItemSelected onItemSelected) {

        if(EditImageActivity.isEditingForSticker)
        {
            Log.d("FILTER_REMOVED","sdsfg");

            mOnItemSelected = onItemSelected;
            mToolList.add(new ToolModel("Text", R.drawable.text_tool, ToolType.TEXT));
            mToolList.add(new ToolModel("Brush", R.drawable.brush_tool, ToolType.BRUSH));
            mToolList.add(new ToolModel("Eraser", R.drawable.eraser_tool, ToolType.ERASER));
            mToolList.add(new ToolModel("Emoji", R.drawable.emoji_tool, ToolType.EMOJI));
            mToolList.add(new ToolModel("Sticker", R.drawable.sticker_tool, ToolType.STICKER));
        }
        else{
            Log.d("FILTER_ADDED","sdgsdgsdg");

            mOnItemSelected = onItemSelected;
            mToolList.add(new ToolModel("Text", R.drawable.text_tool, ToolType.TEXT));
            mToolList.add(new ToolModel("Brush", R.drawable.brush_tool, ToolType.BRUSH));
            mToolList.add(new ToolModel("Eraser", R.drawable.eraser_tool, ToolType.ERASER));
            mToolList.add(new ToolModel("Filter", R.drawable.filter_tool, ToolType.FILTER));
            mToolList.add(new ToolModel("Emoji", R.drawable.emoji_tool, ToolType.EMOJI));
            mToolList.add(new ToolModel("Sticker", R.drawable.sticker_tool, ToolType.STICKER));
        }


    }

    public interface OnItemSelected {
        void onToolSelected(ToolType toolType);
    }

    class ToolModel {
        private String mToolName;
        private int mToolIcon;
        private ToolType mToolType;

        ToolModel(String toolName, int toolIcon, ToolType toolType) {
            mToolName = toolName;
            mToolIcon = toolIcon;
            mToolType = toolType;
        }

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.pe_row_editing_tools, parent, false);
        context=view.getContext();
        Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(context));
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ToolModel item = mToolList.get(position);
        holder.txtTool.setText(item.mToolName);
        holder.imgToolIcon.setImageResource(item.mToolIcon);
    }

    @Override
    public int getItemCount() {
        return mToolList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgToolIcon;
        TextView txtTool;

        ViewHolder(View itemView) {
            super(itemView);
            Thread.setDefaultUncaughtExceptionHandler(new ErrorHandlerListener(itemView.getContext()));
            imgToolIcon = itemView.findViewById(R.id.imgToolIcon);
            txtTool = itemView.findViewById(R.id.txtTool);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mOnItemSelected.onToolSelected(mToolList.get(getLayoutPosition()).mToolType);



                    if(EditImageActivity.isEditingForSticker)
                    {
                        if(getLayoutPosition()==0)
                        {
                            EditImageActivity.unHideTextStyle();
                        }
                        else{
                            EditImageActivity.hideTextStyle();
                        }

                    }
                    else{
                        if(getLayoutPosition()==0)
                        {
                            EditImageActivity.unHideTextStyle();
                        }
                        else{
                            EditImageActivity.hideTextStyle();
                        }
                    }

                    if(!EditImageActivity.isEditingForSticker)
                    {
                        if(getLayoutPosition()==3)
                        {
                           System.out.println("Filter selecetd");
                           //EditImageActivity.discard_button.setVisibility(View.GONE);
                            ((EditImageActivity)context).saveImage.setVisibility(View.GONE);
                          // EditImageActivity.saveImage.setVisibility(View.GONE);
                            ((EditImageActivity)context).pe_close_button.setVisibility(View.VISIBLE);
                           //EditImageActivity.pe_close_button.setVisibility(View.VISIBLE);
                            ((EditImageActivity)context).undo_redo_tools_SUB_layout.setVisibility(View.GONE);
                          // EditImageActivity.undo_redo_tools_SUB_layout.setVisibility(View.GONE);
                        }
                    }




                }
            });
        }
    }
}
