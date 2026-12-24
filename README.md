# DocumentationFinder
This project is a Java application that helps you find documentation for build minecraft plugins. 
For example, is the method Material.getMaterial exists in Minecraft 1.8.6?
Or is the class MaterialData exists in Minecraft 1.19.2?

# How to install:
- Clone the repository
- Open with an IDE (I use IntelliJ IDEA)
- Edit the config.yml file in src/main/resources/config.yml
- If you use IntelliJ IDEA you can build with Builder configuration otherwise you have to execute in order:
  - mvn clean install
  - jpackage --type app-image --name DocumentationFinder --input target --main-jar DocumentationFinder-1.0.jar
- Open the folder DocumentationFinder (brother of src)
- Execute the DocumentationFinder.exe file
- Optional: Open the DocumentationFinder folder create a shortcut to Desktop and execute it
- Enjoy!

# How to use:
- Execute DocumentationFinder.exe generated from IntelliJ IDEA or in the GitHub Actions!
- Enjoy!