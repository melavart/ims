# Resources - Config
This folder contains all config templates which should be put inside the config directory OUTSIDE the JAR
allowing for easy configurations without rebuilding the application.

Put all files which need to be in the ./config file in this folder and append a .template suffix.

With all the files in-place, put the filename also in the config.index file.
This file will be read by the config initializer, and all files listed there will be put in the ./config folder.

DO NOT put .properties files inside this folder, since SpringBoot will use them!
That is the reason why you need to add the .template suffix.