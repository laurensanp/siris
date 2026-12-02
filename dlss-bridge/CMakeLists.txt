# Linux build of the bridge (libsiris.so). The Windows build is build.bat.
cmake_minimum_required(VERSION 3.16)
project(siris CXX)

if(NOT CMAKE_SYSTEM_NAME STREQUAL "Linux")
    message(FATAL_ERROR "This file builds the Linux bridge; on Windows use build.bat")
endif()

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
if(NOT CMAKE_BUILD_TYPE)
    set(CMAKE_BUILD_TYPE Release)
endif()

if(NOT DEFINED ENV{JAVA_HOME})
    message(FATAL_ERROR "set JAVA_HOME to a JDK 25 (for jni.h)")
endif()
set(NGX ${CMAKE_SOURCE_DIR}/third_party/ngx)
if(NOT EXISTS ${NGX}/include)
    message(FATAL_ERROR "run fetch-deps.sh first")
endif()

add_library(siris SHARED src/bridge.cpp src/jni.cpp)
target_include_directories(siris PRIVATE
    ${NGX}/include
    ${CMAKE_SOURCE_DIR}/third_party/vulkan-headers/include
    $ENV{JAVA_HOME}/include
    $ENV{JAVA_HOME}/include/linux)
target_compile_options(siris PRIVATE -Wall -fvisibility=hidden)
# Only siris_* and JNI symbols are exported; libstdc++/libgcc are linked in so the library loads on any distro.
target_link_options(siris PRIVATE -static-libstdc++ -static-libgcc -Wl,--exclude-libs,ALL)
target_link_libraries(siris PRIVATE ${NGX}/lib/libnvsdk_ngx.a dl pthread)
set_target_properties(siris PROPERTIES
    LIBRARY_OUTPUT_DIRECTORY ${CMAKE_SOURCE_DIR}/out
    PREFIX "lib")

file(GLOB DLSS_SO ${NGX}/bin/libnvidia-ngx-dlss.so.*)
add_custom_command(TARGET siris POST_BUILD
    COMMAND ${CMAKE_COMMAND} -E copy ${DLSS_SO} ${CMAKE_SOURCE_DIR}/out/)
