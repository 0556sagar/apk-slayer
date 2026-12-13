cmake_minimum_required(VERSION 3.18.1)

project("apkslayer")

add_library(
    decompiler
    SHARED
    decompiler.cpp
    native-lib.cpp
)

find_library(
    log-lib
    log
)

target_link_libraries(
    decompiler
    ${log-lib}
)
