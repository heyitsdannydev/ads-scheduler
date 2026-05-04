package com.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.io.File;
import java.io.IOException;

public class Seed {
    private static Seed instance;

    Integer amountOfUserTypes = 4;
    Integer amountOfSlots = 25;

    Integer amountOfCompanies = 20;
    Integer amountOfAdsByCompany = 50;
    Integer amountOfCompetitors = 5;

    float maxPrice = 0.3f;

    public Map<Integer, Company> companies;
    public Map<Integer, Ad> ads;
    public Map<Integer, UserType> userTypes;

    private Seed() {
        this.companies = new HashMap<>();
        this.ads = new HashMap<>();
        this.userTypes = new HashMap<>();
    }

    public static Seed getInstance() {
        if (instance == null) {
            instance = new Seed();
        }
        return instance;
    }

    public void showSolution() {
        for (UserType userType : userTypes.values()) {
            System.out.println("User type id:" + userType.id);
            for (Ad ad : userType.ads) {
                System.out.println("Ad id:" + ad.id);
            }
            System.out.println("----------");
        }
    }

    public void generate() {
        Integer adId = 1;

        for (Integer companyId = 1; companyId <= this.amountOfCompanies; companyId++) {
            Company company = new Company(companyId);
            for (Integer i = 1; i <= this.amountOfAdsByCompany; i++) {
                float price = this.maxPrice * (new Random()).nextFloat();
                Ad ad = new Ad(adId, company, price);
                this.ads.put(ad.id, ad);
                adId += 1;
            }
            this.companies.put(company.id, company);
        }

        for (Company company : this.companies.values()) {
            List<Company> competitors = this.getNRandomCompanies(company, this.amountOfCompetitors);
            for (Company competitor : competitors) {
                company.addCompetitor(competitor);
                competitor.addCompetitor(company);
            }
        }

        for (Integer userTypeId = 1; userTypeId <= this.amountOfUserTypes; userTypeId++) {
            UserType userType = new UserType(userTypeId);

            Map<Integer, Float> matchings = new HashMap<>();
            for (Ad ad : this.ads.values()) {
                float matching = (new Random()).nextFloat();
                matchings.put(ad.id, matching);
            }

            userType.setMatchings(matchings);

            this.userTypes.put(userType.id, userType);
        }

    }

    public List<Company> getNRandomCompanies(Company company, int n) {
        List<Company> companies = new ArrayList<>(this.companies.values());
        companies.remove(company);
        Collections.shuffle(companies, new Random());
        return companies.subList(0, n);
    }

    public void cleanUserTypes() {
        for (UserType userType : this.userTypes.values()) {
            userType.clearAds();
        }
    }

    public float getRevenue() {
        float revenue = 0.0f;
        for (UserType userType : this.userTypes.values()) {
            for (Ad ad : userType.ads) {
                revenue += ad.price * userType.matchings.getOrDefault(ad.id, 0.0f);

            }
        }
        return revenue;
    }

    public boolean validSolution() {
        for (UserType userType : this.userTypes.values()) {
            Set<Company> companies = new HashSet<>();
            for (Ad ad : userType.ads) {
                companies.add(ad.company);
            }
            for (Company company1 : companies) {
                for (Company company2 : companies) {
                    if (company1.id == company2.id) {
                        continue;
                    }
                    if (company1.isCompetitor(company2)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public void saveInstance() throws IOException {
        this.generate();

        ObjectMapper objectMapper = new ObjectMapper();

        for (UserType userType : this.userTypes.values()) {
            ObjectNode jsonNode = this.getJsonNode();

            ObjectNode matchings = objectMapper.createObjectNode();
            for (Map.Entry<Integer, Float> entry : userType.matchings.entrySet()) {
                matchings.put(String.valueOf(entry.getKey()), entry.getValue());
            }

            jsonNode.put("userTypeId", userType.id);
            jsonNode.set("matchings", matchings);
            String pathName = "instances/userTypes/" + String.valueOf(userType.id) + ".json";
            objectMapper.writeValue(new File(pathName), jsonNode);
        }

        for (Company company : this.companies.values()) {
            ArrayNode arrayNode = objectMapper.createArrayNode();
            for (Company competitor : company.competitors) {
                arrayNode.add(competitor.id);
            }
            ObjectNode jsonNode = this.getJsonNode();
            jsonNode.set("competitors", arrayNode);
            jsonNode.put("companyId", company.id);
            String pathName = "instances/companies/" + String.valueOf(company.id) + ".json";
            objectMapper.writeValue(new File(pathName), jsonNode);
        }

        for (Ad ad : this.ads.values()) {
            ObjectNode jsonNode = this.getJsonNode();
            jsonNode.put("adId", ad.id);
            jsonNode.put("companyId", ad.company.id);
            jsonNode.put("price", ad.price);
            String pathName = "instances/ads/" + String.valueOf(ad.id) + ".json";
            objectMapper.writeValue(new File(pathName), jsonNode);
        }
    }

    public ObjectNode getJsonNode() {
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode jsonNode = objectMapper.createObjectNode();
        return jsonNode;
    }

}
