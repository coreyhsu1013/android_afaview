package remotedvr.swiftconnection.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import com.icatchinc.dvr.library.R;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChannelsAdapter extends SimpleAdapter {

    public static final String NAME = "channelName";
    public static final String ID   = "channelId";
    private Context mContext;
    
    private List<? extends Map<String, ?>> mList;
    HashMap<Integer, Boolean> mState = new HashMap<Integer, Boolean>();
    
    public ChannelsAdapter(Context context, List<? extends Map<String, ?>> list,
                           int resource, String[] from, int[] to) {
        
        super(context, list, resource, from, to);

        mList    = list;
        mContext = context;
        for (int i = 0; i< mList.size(); i++)
            mState.put(i, true);

        notifyDataSetChanged();
    }


    boolean getChecked(int index) {

        return mState.get(index);
    }
    
    public boolean[] getChannelsCheckedArray() {
        
        boolean[] checked = new boolean[mState.size() - 1];
        for (int i = 0; i < checked.length; i++)
            checked[i] = mState.get(i+1);
        return checked;
    }

    public int getChannelsChecked() {
        
        int chbits = 0;
        for (int i = 0; i < mState.size()-1; i++) {
            
            if (mState.get(i+1))
                chbits |= 1 << i;
        }
        
        return chbits;
    }
    
    public void setChannelsChecked(int chbits) {
        
        boolean all = true;
        for (int i = 0; i < mState.size()-1; i++) {
            
            int index = i+1;
            if ((chbits & (1 << i)) > 0)
                mState.put(index, true);

            else {
                mState.put(index, false);
                all = false;
            }
        }
        
        mState.put(0, all);
        notifyDataSetChanged();
    }

    /**
     * "position" is items of the ListView which present on screen, not the index of the item
     * of the ListView
     */
    @Override
    public View getView(final int position, View row, final ViewGroup parent) {
        
        LayoutInflater inflater = 
                (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        
        if (row == null)
            row = inflater.inflate(R.layout.listview_row_backup_channels, null);

		HashMap<String, Object> item = (HashMap<String, Object>) getItem(position);
        int id = (Integer) item.get(ID);
        
        TextView name = (TextView) row.findViewById(R.id.backup_channels_name);
        name.setText(item.get(NAME).toString());
        
        CheckBox check = (CheckBox) row.findViewById(R.id.backup_channels_checked);
        check.setClickable(false);
        check.setChecked(mState.get(id));
        

        row.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {
                
                CheckBox check = (CheckBox) v.findViewById(R.id.backup_channels_checked);

                boolean state = !check.isChecked();
                int id = (Integer) mList.get(position).get(ID);
                
                // update self checked state
                mState.put(id, state);
                check.setChecked(state);
                
                if (id == 0) {
                
                    for (int i = 1; i < mState.size(); i++)
                        mState.put(i, state);
                }
                else {

                    boolean allChecked = true;
                    for (int i = 1; i < mState.size(); i++) {
                            
                        if (!mState.get(i)) {
                            allChecked = false;
                            break;
                        }
                    }
                    mState.put(0, allChecked);
                }
                
                notifyDataSetChanged();
            }
        });

        return row;
    }

}
