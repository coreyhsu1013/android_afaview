package remotedvr.swiftconnection.Beans;

import java.io.Serializable;

public class BackupInfo implements Comparable<BackupInfo>, Serializable {
    public int mId;
    public String mFileName;
    public long mFileSize;
    public int mDownloadingProgress;
    public int mDownloadingStatus;
    public boolean mIsOnStoping;
    public long mTimeOfAddingToDownload;

    public BackupInfo(int mId, String mFileName, long mFileSize, int mDownloadingProgress, int mDownloadingStatus, boolean mIsOnStoping, long mTimeOfAddingToDownload) {
        this.mId = mId;
        this.mFileName = mFileName;
        this.mFileSize = mFileSize;
        this.mDownloadingProgress = mDownloadingProgress;
        this.mDownloadingStatus = mDownloadingStatus;
        this.mIsOnStoping = mIsOnStoping;
        this.mTimeOfAddingToDownload = mTimeOfAddingToDownload;
    }

    public void setId(int mId) {
        this.mId = mId;
    }

    public void setFileName(String mFileName) {
        this.mFileName = mFileName;
    }

    public void setFileSize(long mFileSize) {
        this.mFileSize = mFileSize;
    }

    public void setDownloadingProgress(int mDownloadingProgress) {
        this.mDownloadingProgress = mDownloadingProgress;
    }

    public void setDownloadingStatus(int mDownloadingStatus) {
        this.mDownloadingStatus = mDownloadingStatus;
    }

    public void setIsOnStoping(boolean mIsOnStoping) {
        this.mIsOnStoping = mIsOnStoping;
    }

    public void setTimeOfAddingToDownload(long mTimeOfAddingToDownload) {
        this.mTimeOfAddingToDownload = mTimeOfAddingToDownload;
    }

    @Override
    public int compareTo(BackupInfo backupInfo) {
        if (this.mTimeOfAddingToDownload > backupInfo.mTimeOfAddingToDownload) {
            return -1;
        }
        else if (this.mTimeOfAddingToDownload < backupInfo.mTimeOfAddingToDownload) {
            return 1;
        }
        else {
            return 0;
        }
    }
}
