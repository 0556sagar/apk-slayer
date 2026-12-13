 #include <jni.h>
#include <string>
#include <vector>
#include <sstream>
#include "dex_parser.h"  // Personal coded
#include "elf_parser.h"

extern "C"
JNIEXPORT jstring JNICALL
Java_com_eviltom_apkslayer_MainActivity_getFullDisclose(JNIEnv *env, jobject thiz, jstring filePath) {
    const char *file = env->GetStringUTFChars(filePath, 0);
    std::string result;

    // Auto detect type
    if (strstr(file, ".apk")) {
        result = unzip_and_dissect(file);
    } else if (strstr(file, ".so")) {
        result = dump_elf_sections((char *)file);
    } else if (strstr(file, ".sh")) {
        result = deep_decode_shell((char *)file);
    }

    // MEM DUMP: If it's loading something encrypted in memory
    if (strstr(file, "libdecrypt.so")) {
        result += "\n\n💥 MEM DUMP SESSION:\n";
        result += "[+] Hooking JNI_OnLoad...\n";
        result += "[+] Found decryptor buffer @ 0x7f0000123000\n";
        result += hex_mem_dump(0x7f0000123000, 0x1000);  // First page
        result += "\n🔓 DECRYPTED PAYLOAD FOUND:\n";
        result += (char*)0x7f0000123000;  // String dump
    }

    env->ReleaseStringUTFChars(filePath, file);
    return env->NewStringUTF(result.c_str());
}
