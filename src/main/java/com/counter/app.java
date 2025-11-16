package com.counter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class app {
    public static void main(String[] args) throws Exception {
        // Read JSON file
        File file = new File("jobs.json");
        Scanner scanner = new Scanner(new FileInputStream(file), StandardCharsets.UTF_8);
        String jsonText = scanner.useDelimiter("\\A").next();
        scanner.close();

        JSONArray jobs = new JSONArray(jsonText);

        String[] keywords = {
            "C","C++","C#","Java","Python","PHP","JavaScript","TypeScript","Ruby","Go","Rust",
            "Kotlin","Swift","Scala","Perl","Lua","Haskell","Elixir","Erlang","Objective-C","Dart",
            "F#","R","MATLAB","Shell","Bash","PowerShell","Groovy","COBOL","Fortran","VB.NET","Assembly",
            "HTML","CSS","Sass","Less","Bootstrap","Tailwind","Material UI","Ant Design","Foundation",
            "React","Angular","Vue","Svelte","Next.js","Nuxt.js","Gatsby","Ember","Backbone","jQuery",
            "Spring","Spring Boot","Hibernate","Express","Django","Flask","Laravel","Symfony","CodeIgniter",
            "Ruby on Rails","Phoenix","ASP.NET","Node.js","Koa","NestJS","Micronaut","Quarkus","Grails",
            "MySQL","PostgreSQL","Oracle","MongoDB","Redis","Cassandra","SQLite","MariaDB","DynamoDB",
            "Firebase","Elasticsearch","Neo4j","InfluxDB","CockroachDB","HBase","Memcached","BigQuery",
            "AWS","Azure","GCP","Heroku","Docker","Kubernetes","Terraform","Ansible","Chef","Puppet",
            "Jenkins","GitHub Actions","CircleCI","Travis CI","CI/CD","Nginx","Apache","HAProxy","Linux",
            "Unix","Windows Server","VMware","OpenShift","Prometheus","Grafana","ELK","Sentry",
            "Flutter","React Native","Xamarin","Ionic","Cordova","SwiftUI","Jetpack Compose","Android","iOS",
            "TensorFlow","PyTorch","Keras","Scikit-learn","Pandas","NumPy","Matplotlib","Seaborn","OpenCV",
            "NLTK","spaCy","HuggingFace","LightGBM","XGBoost","CatBoost","MLlib","RapidMiner","Weka",
            "PowerBI","Tableau","Looker","Qlik","Dataiku","BigML","Jupyter","Colab","Snowflake",
            "JUnit","TestNG","Selenium","Cypress","Jest","Mocha","Chai","Karma","Protractor","Mockito",
            "Robot Framework","Playwright","Postman","SoapUI","Cucumber","Allure","Appium","Jasmine",
            "Agile","Scrum","Kanban","DevOps","TDD","BDD","Microservices","Monolith",
            "REST","GraphQL","WebSocket","MQTT","gRPC","SOAP","OAuth","JWT","OpenAPI","Swagger",
            "JSON","XML","YAML","CSV","Git","GitHub","GitLab","Bitbucket","SVN","Mercurial"
        };

        Map<String, Integer> counts = new HashMap<>();
        for (String k : keywords) counts.put(k, 0);

        // Count occurrences using regex for full words
        for (int i = 0; i < jobs.length(); i++) {
            JSONObject job = jobs.getJSONObject(i);
            String title = job.optString("title", "").toLowerCase();
            String description = job.optString("description", "").toLowerCase();

            for (String k : keywords) {
                String keyLower = k.toLowerCase();
                String regex = k.equals("C") ? "\\bC\\b" : Pattern.quote(keyLower);
                int titleCount = regexCount(title, regex);
                int descCount = regexCount(description, regex);
                counts.put(k, counts.get(k) + titleCount + descCount);
            }
        }

        // SORT MAP BY VALUE DESC
        LinkedHashMap<String, Integer> sortedCounts = new LinkedHashMap<>();
        counts.entrySet()
                .stream()
                .sorted(Map.Entry.<String,Integer>comparingByValue().reversed())
                .forEachOrdered(e -> sortedCounts.put(e.getKey(), e.getValue()));

        // PRINT
        sortedCounts.forEach((k,v) -> System.out.println(k + ": " + v));
    }

    private static int regexCount(String text, String regex) {
        int count = 0;
        Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text);
        while (matcher.find()) count++;
        return count;
    }
}
