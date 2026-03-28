package com.icatchinc.dvr.Beans;

public class BackupFile {
    private String recordDate;
    private String fileName;
    private String fileSize;
    private String channel;
    private String uploadDate;

    public BackupFile(String recordDate, String fileName, String fileSize, String channel, String uploadDate) {
        this.recordDate = recordDate;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.channel = channel;
        this.uploadDate = uploadDate;
    }

    public String getRecordDate() {
        return this.recordDate;
    }

    public String getFileName() {
        return this.fileName;
    }

    public String getFileSize() {
        return this.fileSize;
    }

    public String getChannel() {
        return this.channel;
    }

    public String getUploadDate() {
        return this.uploadDate;
    }
}
