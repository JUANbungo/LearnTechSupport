cmake_minimum_required(VERSION 3.15)
project(logscan CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_executable(logscan src/logscan.cpp)

install(TARGETS logscan RUNTIME DESTINATION bin)
