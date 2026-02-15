# Country routing

You need `countries.json` in the project root. Get it from here:  
https://raw.githubusercontent.com/mledoze/countries/master/countries.json  
(Save as `countries.json` in the same folder as `pom.xml`.)

Then:

```
mvn clean package
mvn spring-boot:run
```

App runs on 8080. Hit `GET /routing/CZE/ITA` (or any two cca3 codes) to get a land route. Returns 400 if there’s no path.
