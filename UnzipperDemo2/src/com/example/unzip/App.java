package com.example.unzip;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Path zip;
        Path out;
        
        // Si no hay argumentos, solicitar archivo al usuario
        if (args.length == 0) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Bienvenido al Descompresor de Archivos PKZ");
            System.out.println("==========================================");
            
            System.out.print("Ingrese la ruta del archivo .pkz (o presione Enter para usar 'archivo.pkz'): ");
            String inputZip = scanner.nextLine().trim();
            zip = inputZip.isEmpty() ? Paths.get("archivo.pkz") : Paths.get(inputZip);
            
            scanner.close();
        } else {
            // Usar argumentos de línea de comandos
            zip = Paths.get(args[0]);
        }

        // Generar ruta de salida automáticamente
        out = generateOutputPath(zip);
        
        System.out.println("Descomprimiendo: " + zip.toAbsolutePath());
        System.out.println("Destino: " + out.toAbsolutePath());

        try {
            Unzipper unzipper = new Unzipper();
            int extractedFiles = unzipper.unzip(zip, out);
            System.out.println("✔ Listo. " + extractedFiles + " archivos descomprimidos.");
        } catch (IOException e) {
            System.err.println("✘ Error: " + e.getMessage());
            e.printStackTrace();
        } catch (SecurityException e) {
            System.err.println("✘ Error de seguridad: " + e.getMessage());
        }
    }
    
    /**
     * Genera automáticamente la ruta de salida
     * Quita la extensión .pkz, añade "_descomprimido" y mantiene la extensión original
     */
    private static Path generateOutputPath(Path inputPath) {
        String fileName = inputPath.getFileName().toString();
        
        // Quitar extensión .pkz si existe
        if (fileName.toLowerCase().endsWith(".pkz")) {
            fileName = fileName.substring(0, fileName.length() - 4);
            
            // Buscar la última extensión antes de .pkz
            int lastDotIndex = fileName.lastIndexOf('.');
            if (lastDotIndex > 0) {
                // Separar nombre base y extensión
                String baseName = fileName.substring(0, lastDotIndex);
                String extension = fileName.substring(lastDotIndex);
                
                // Añadir sufijo antes de la extensión
                fileName = baseName + "_descomprimido" + extension;
            } else {
                // No hay extensión adicional, solo añadir sufijo
                fileName = fileName + "_descomprimido";
            }
        } else {
            // El archivo no tiene extensión .pkz, añadir sufijo al final
            fileName = fileName + "_descomprimido";
        }
        
        // Devolver en el mismo directorio que el archivo original
        return inputPath.getParent() != null 
                ? inputPath.getParent().resolve(fileName)
                : Paths.get(fileName);
    }
}