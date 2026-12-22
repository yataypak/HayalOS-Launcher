package com.hayalos.launcher;

interface IHayalShizukuUserService {
    boolean forceStopPackage(String packageName);
    String runningProcesses();
    boolean sendRemoteKey(int keyCode);
    boolean setPackageEnabled(String packageName, boolean enabled);
}
