public class MainActivity extends AppCompatActivity {
    private ActivityResultLauncher<Intent> picker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getData() != null) {
                    Uri uri = result.getData().getData();
                    String path = new File(getCacheDir(), "input").getAbsolutePath();
                    copyFile(this, uri, path);
                    new AnalyzeTask().execute(path);
                }
            }
    );

    class AnalyzeTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... paths) {
            String path = paths[0];
            File file = new File(path);
            String ext = path.substring(path.lastIndexOf("."));
            StringBuilder out = new StringBuilder();

            if (ext.equals(".apk")) {
                out.append(analyzeAPK(path));
            } else if (ext.equals(".so")) {
                out.append(analyzeSO(path));
            } else if (ext.equals(".sh")) {
                out.append(analyzeSH(path));
            } else {
                out.append("🔍 Unknown file type. Hex dump:\n").append(hexDump(file));
            }

            // Full in-memory disclosure
            return out.toString();
        }

        @Override
        protected void onPostExecute(String result) {
            TextView tv = findViewById(R.id.tvSource);
            tv.setText(result);
            tv.setTextColor(Color.WHITE);
        }
    }

    private String analyzeAPK(String path) {
        StringBuilder report = new StringBuilder();
        try (ZipFile zip = new ZipFile(path)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                report.append("[📁] ").append(entry.getName()).append("\n");
                if (entry.getName().endsWith("classes.dex")) {
                    DexFile dex = new DexFile(zip.getInputStream(entry));
                    for (ClassDef cls : dex.getClasses()) {
                        report.append("\n🟢 CLASS: ").append(cls.getName()).append("\n");
                        for (Method m : cls.getMethods()) {
                            report.append("  🧩 METHOD: ").append(m.getName()).append("\n");
                        }
                        // **SEND TO JADXR FOR SOURCE RECONSTRUCTION**
                        report.append("\n```\n").append(getJavaSourceFromDex(cls)).append("\n```\n");
                    }
                }
            }
        } catch (Exception e) {
            report.append("💥 Failed to unpack APK: ").append(e.getMessage());
        }
        return report.toString();
    }

    private String analyzeSO(String path) {
        try {
            byte[] data = Files.readAllBytes(Paths.get(path));
            // Check ELF
            if (data[0] == 0x7F && data[1]=='E' && data[2]=='L' && data[3]=='F') {
                return "[✅] ELF file\n" +
                       disassembleSections(data) +
                       "\n" + scanForStrings(data) +
                       "\n" + findXorKeys(data) +
                       "\n" + autoDumpJNIHooks(path);
            }
        } catch (Exception e) {
            return "❌ SO read failed";
        }
        return "⚠️ Not valid ELF";
    }

    private String analyzeSH(String path) {
        String script = readShell(path);
        if (script.contains("base64") || script.contains("openssl")) {
            return "[⚠️ ENCRYPTED SCRIPT DETECTED]\n" +
                   extractAndDecodeShell(script) +
                   "\n" +
                   "[🧠] Decoded:\n" + decryptEmbeddedScript(script);
        }
        return "[📜 PLAIN SCRIPT]\n" + script;
    }

    // Full hex dump of any unknown binary
    private String hexDump(File file) {
        byte[] bytes = new byte[1024];
        StringBuilder hex = new StringBuilder();
        try (FileInputStream f = new FileInputStream(file)) {
            int ch;
            int off = 0;
            while ((ch = f.read()) != -1) {
                if (off % 16 == 0) hex.append(String.format("\n%08X ", off));
                hex.append(String.format("%02X ", ch));
                off++;
                if (off > 512) break; // preview
            }
        } catch (Exception e) {}
        return hex.toString();
    }
}
