package com.haygiir.app.utils;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class LiteratureManager {
    private final Context context;

    public LiteratureManager(Context context) {
        this.context = context;
    }

    public String getRelevantContext(String query) {
        StringBuilder contextBuilder = new StringBuilder();
        AssetManager am = context.getAssets();
        
        try {
            // Ստանում ենք բոլոր ֆայլերը literature թղթապանակից
            String[] files = am.list("literature");
            if (files == null) return "";

            String[] keywords = query.toLowerCase().split("\\s+");
            
            for (String fileName : files) {
                // Մշակում ենք միայն .txt ֆայլերը
                if (!fileName.endsWith(".txt")) continue;

                String content = readFile("literature/" + fileName);
                String[] paragraphs = content.split("\\n\\s*\\n");
                
                int count = 0;
                for (String paragraph : paragraphs) {
                    if (paragraph.length() < 20) continue;
                    
                    boolean match = false;
                    for (String keyword : keywords) {
                        if (keyword.length() > 3 && paragraph.toLowerCase().contains(keyword)) {
                            match = true;
                            break;
                        }
                    }
                    
                    if (match) {
                        contextBuilder.append(paragraph).append("\n\n");
                        count++;
                    }
                    if (count > 5) break; 
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        String result = contextBuilder.toString();
        // Limit total context size to avoid token limits (approx 3000 chars)
        if (result.length() > 3000) {
            result = result.substring(0, 3000) + "...";
        }
        return result;
    }

    private String readFile(String path) throws IOException {
        AssetManager am = context.getAssets();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(am.open(path)))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }
}