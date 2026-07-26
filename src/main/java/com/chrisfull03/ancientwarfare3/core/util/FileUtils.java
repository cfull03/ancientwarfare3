package com.chrisfull03.ancientwarfare3.core.util;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class FileUtils {
	private FileUtils() {}

	public static void exportToFile(Path exportFile, List<String> rows) {
		try {
			Path parent = exportFile.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			try (BufferedWriter writer = Files.newBufferedWriter(exportFile)) {
				for (String row : rows) {
					writer.write(row);
					writer.newLine();
				}
			}
		} catch (IOException e) {
			AncientWarfareCore.LOG.error("Error exporting file: {}", exportFile.toAbsolutePath(), e);
		}
	}
}
