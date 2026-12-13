#!/bin/bash

#put commands here to compile and run your app from command line\
javac src/main/BankAccount.java src/main/Bank.java src/main/MainMenu.java
java -cp src main.MainMenu
