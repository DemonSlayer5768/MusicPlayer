package com.ldt.musicr.util;

public final class MusicFolderFilter {
    private MusicFolderFilter() {
    }

    public static boolean isPathAllowed(String folderPath, String filePath) {
        if (folderPath == null || folderPath.trim().isEmpty()) {
            return true;
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }

        String folder = normalize(folderPath);
        String file = normalize(filePath);
        return file.equals(folder) || file.startsWith(folder.endsWith("/") ? folder : folder + "/");
    }

    private static String normalize(String path) {
        String normalized = path.replace('\\', '/');
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
