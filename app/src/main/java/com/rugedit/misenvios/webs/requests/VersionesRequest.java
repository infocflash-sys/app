package com.rugedit.misenvios.webs.requests;

public class VersionesRequest {
    private int version;
    private String info;

    public String getInfo() {
        return info;
    }
    public int getVersion() { return version; }

    public void setInfo(String info) {
        this.info = info;
    }
    public void setVersion(int Version) { version = Version; }
}
