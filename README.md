# XNAT Clara Development Plugin #

Support for running Clara training and deploy pipelines.

# Building #

To build the XNAT Clara plugin:

1. If you haven't already, clone this repository and cd to the newly cloned folder.
1. Build the plugin: `./gradlew jar` (on Windows, you can use the batch file: `gradlew.bat jar`). This should build the plugin in the file **build/libs/xnat-template-plugin-1.0.0.jar** (the version may differ based on updates to the code).
1. Copy the plugin jar to your plugins folder: `cp build/libs/xnatx-clara-plugin-1.0.0.jar /data/xnat/home/plugins`

