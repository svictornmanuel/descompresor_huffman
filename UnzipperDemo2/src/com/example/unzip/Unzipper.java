package com.example.unzip;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Unzipper {

    public int unzip(Path zipFile, Path outputDir) throws IOException {
        // Verificar que el archivo existe
        if (!Files.exists(zipFile)) {
            throw new IOException("El archivo " + zipFile.getFileName() + " no existe.");
        }
        
        // Verificar que es un archivo regular
        if (!Files.isRegularFile(zipFile)) {
            throw new IOException("La ruta especificada no es un archivo válido.");
        }
        
        // Crear directorio de salida si no existe
        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir);
        }
        
        int fileCount = 0;

        try (InputStream is = Files.newInputStream(zipFile);
             ZipInputStream zis = new ZipInputStream(is)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                // Prevención de vulnerabilidad Zip Slip
                Path newFile = outputDir.resolve(entry.getName()).normalize();
                
                if (!newFile.startsWith(outputDir.normalize())) {
                    throw new IOException("Entrada ZIP maliciosa: " + entry.getName());
                }
                
                if (entry.isDirectory()) {
                    // Crear todos los directorios por si acaso contienen archivos válidos
                    Files.createDirectories(newFile);
                } else {
                    // Verificar si el archivo es de un tipo permitido (.txt o .mpeg/.mpg)
                    if (isAllowedFileType(entry.getName())) {
                        // Crear directorios padres si no existen
                        Path parentDir = newFile.getParent();
                        if (parentDir != null && !Files.exists(parentDir)) {
                            Files.createDirectories(parentDir);
                        }
                        
                        // Copiar el archivo
                        Files.copy(zis, newFile, StandardCopyOption.REPLACE_EXISTING);
                        fileCount++;
                        System.out.println("✓ Descomprimido: " + entry.getName());
                    } else {
                        System.out.println("✗ Ignorado: " + entry.getName() + " (tipo de archivo no permitido)");
                    }
                }
                zis.closeEntry();
            }
        }
        
        return fileCount;
    }
    
    /**
     * Verifica si un archivo tiene una extensión permitida
     * @param fileName Nombre del archivo
     * @return true si es .txt, .mpeg o .mpg, false en caso contrario
     */
    private boolean isAllowedFileType(String fileName) {
        String lowerCaseName = fileName.toLowerCase();
        return lowerCaseName.endsWith(".txt") || 
               lowerCaseName.endsWith(".mpeg") || 
               lowerCaseName.endsWith(".mpg");
    }
}