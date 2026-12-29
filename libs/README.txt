Copiez ici le fichier .jar du serveur / SDK Hytale avant de compiler dans IntelliJ IDEA.
build.gradle le chargera automatiquement via compileOnly fileTree(dir: 'libs', include: ['*.jar']).
