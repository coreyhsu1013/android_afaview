package remotedvr.swiftconnection.Notification;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;


public class NotificationOptionFragment extends DialogFragment {

    private NotificationOptionListener m_listener;

    public static NotificationOptionFragment newInstance(NotificationOptionListener listener) {
        NotificationOptionFragment frag = new NotificationOptionFragment();
        frag.m_listener = listener;
//        Bundle args = new Bundle();
//        args.putInt("title", title); // pass variable 'title'
//        frag.setArguments(args);
        return frag;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        Dialog dialog = new AlertDialog.Builder(getActivity())
//                .setIcon(R.drawable.ic_launcher_foreground)
                .setTitle("Notification")
                .setMessage("Are you sure to delete this notification?")
                .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final Bundle bundle = NotificationOptionFragment.this.getArguments();
                        int pos = bundle.getInt("pos");
                        int nid = bundle.getInt("nid");
                        if (m_listener != null)
                            m_listener.onNotificationDelete(pos, nid);
                        dialog.dismiss();
                    }
                }).create();

        return dialog;
    }

    @Override
    public void onCancel(DialogInterface dialog) {
        super.onCancel(dialog);
//        getActivity().finish();
    }

    public void show(final FragmentManager fm, int pos, int notificationId) {
        Bundle bundle = new Bundle();
        bundle.putInt("pos", pos);
        bundle.putInt("nid", notificationId);
        setArguments(bundle);
        show(fm, NotificationOptionFragment.class.getSimpleName());
    }

    public interface NotificationOptionListener {
        void onNotificationDelete(int pos, int notificationId);
    }
}
