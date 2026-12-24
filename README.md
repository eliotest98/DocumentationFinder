# DocumentationFinder

# How to use:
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