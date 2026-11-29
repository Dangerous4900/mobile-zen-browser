package com.example.importer;

interface IZenShizukuService {
    void destroy() = 16777114;
    int getUid() = 1;
    String probeBrowserPaths(String packageName, String family) = 2;
    String listDirectoryFiles(String dirPath) = 3;
    long getFileLength(String path) = 4;
    byte[] readFileChunk(String path, long offset, int maxLength) = 5;
    String runShellCommand(String command) = 6;
}
