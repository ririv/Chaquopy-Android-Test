package com.sgm.agentandroid.console;

import android.app.*;
import android.content.res.AssetManager;
import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import com.sgm.agentandroid.utils.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends PythonConsoleActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // On API level 31 and higher, pressing Back in a launcher activity sends it to the back by
        // default, but that would make it difficult to restart the activity.
        // The new way of handling the back button press.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    @Override protected Class<? extends Task> getTaskClass() {
        return Task.class;
    }

    public static class Task extends PythonConsoleActivity.Task {
        public Task(Application app) {
            super(app);
        }

        @Override public void run() {
            try {
                // 复制整个assets目录到应用数据目录
                copyAssetsDir(getApplication().getAssets(), "", new File(getApplication().getFilesDir(), "assets"));
            } catch (IOException e) {
                e.printStackTrace();
            }

            py.getModule("main").callAttr("main");
        }

        private void copyAssetsDir(AssetManager assetManager, String sourceDir, File targetDir) throws IOException {
            String[] files = assetManager.list(sourceDir);
            if (files != null) {
                for (String file : files) {
                    String sourcePath = !sourceDir.isEmpty() ? sourceDir + File.separator + file : file;
                    File targetFile = new File(targetDir, file);

                    // 检查是否为目录
                    String[] subFiles = assetManager.list(sourcePath);
                    if (subFiles != null && subFiles.length > 0) {
                        // 是目录，递归复制
                        targetFile.mkdirs();
                        copyAssetsDir(assetManager, sourcePath, targetFile);
                    } else {
                        // 是文件，复制文件
                        copyFile(assetManager, sourcePath, targetFile);
                    }
                }
            }
        }

        private void copyFile(AssetManager assetManager, String sourcePath, File targetFile) throws IOException {
            try (InputStream in = assetManager.open(sourcePath);
                 OutputStream out = new FileOutputStream(targetFile)) {
                byte[] buffer = new byte[1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
        }
    }
}
