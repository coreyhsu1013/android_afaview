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

public class IPAdapter extends SimpleAdapter {

    public static final String NAME = "ipName";
    public static final String PORT = "ipPort";    
    public static final String ID   = "ipId";
    public static final String TYPE = "ipType";   
    private Context mContext;
    
    private List<? extends Map<String, ?>> mList;
    HashMap<Integer, Boolean>              mState = new HashMap<Integer, Boolean>(); 
    
    private String  m_sSelection = "";
    private int  	m_nSelectionPort = 80;
    private String 	m_sType = "";
    private int		m_nSelection = -1;
    
    public IPAdapter(Context context, List<? extends Map<String, ?>> list,
                     int resource, String[] from, int[] to) {
        
        super(context, list, resource, from, to);

        mList    = list;
        mContext = context;
        for (int i = 0; i< mList.size(); i++)
            mState.put(i, true);

        notifyDataSetChanged();
    }
    
    public void clear(){
    	mState.clear();
    }
    public void addItem(int nPos){
        mState.put(nPos, false);
    }

    public boolean isDuplicates(String sItem){
    	for(int count = 0; count < getCount(); ++count){
			HashMap<String, Object> item = (HashMap<String, Object>) getItem(count);
	        String name = (String) item.get(NAME);
	        
	        if(sItem.equals(name)){
	        	return true;
	        }
    	}
    	return false;
    }
    
    public String getIPSelection(){
    	return m_sSelection;
    }
    
    public int getPortSelection(){
    	return m_nSelectionPort;
    }
    
    public String getTypeSelection(){
    	return m_sType;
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
            row = inflater.inflate(R.layout.listview_row_ip, null);

		HashMap<String, Object> item = (HashMap<String, Object>) getItem(position);
        int id = (Integer) item.get(ID);
        
        TextView name = (TextView) row.findViewById(R.id.ip_name);
        /*String sName = (null != item.get(TYPE).toString() && item.get(TYPE).toString().equals("DVR")) ? item.get(NAME).toString() : 
        	(null != item.get(TYPE).toString() && item.get(TYPE).toString().equals("ONVIF")) ? item.get(NAME).toString()+" IP Camera" : item.get(NAME).toString()+" (maybe) IP Camera" ;*/
        String sName = (null != item.get(TYPE).toString() && item.get(TYPE).toString().equals("DVR")) ? item.get(NAME).toString()+":"+item.get(PORT).toString()+" DVR/NVR" : item.get(NAME).toString()+":"+item.get(PORT).toString()+" IP Camera" ;
        name.setText(sName);
        
        CheckBox check = (CheckBox) row.findViewById(R.id.ip_checked);
        if(null != check) check.setClickable(false);
        if(null != check && mState.size() > id) check.setChecked(mState.get(id));
        

        row.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View v) {
                int id = (Integer) mList.get(position).get(ID);
                
                // update self checked state
                mState.put(id, true);
             
                //update last checked state
                if(-1 != m_nSelection && m_nSelection != id) mState.put(m_nSelection, false);

                notifyDataSetChanged();
                m_nSelection = id;
                m_sSelection = (String) mList.get(position).get(NAME);
                m_nSelectionPort = (Integer) mList.get(position).get(PORT);
                m_sType = (String) mList.get(position).get(TYPE);
            }
        });

        return row;
    }

}
