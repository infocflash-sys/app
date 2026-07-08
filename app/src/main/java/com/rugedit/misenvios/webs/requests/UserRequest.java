package com.rugedit.misenvios.webs.requests;

public class UserRequest {
    private String email;
    private String password;
    private int empresaid;
    private int versiondeapk;

    public int getVersiondeapk() { return versiondeapk; }

    public void setVersiondeapk(int versiondeapk) { this.versiondeapk = versiondeapk; }

    public int getEmpresaid() { return empresaid; }

    public void setEmpresaid(int empresaid) { this.empresaid = empresaid; }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
