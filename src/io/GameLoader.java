package io;

import model.WordleModel;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

//load a WordleModel from a file
public class GameLoader {
    public static void loadInto(WordleModel model, File file) throws IOException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        String s = new String(bytes, StandardCharsets.UTF_8);
        model.deserialize(s);
    }
}
