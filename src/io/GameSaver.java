package io;

import model.WordleModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

// save a WordleModel to a file
public class GameSaver {
    public static void save(WordleModel model, File file) throws IOException {
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(model.serialize());
        }
    }
}
