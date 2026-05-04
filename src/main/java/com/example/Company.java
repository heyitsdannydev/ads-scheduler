package com.example;

import java.util.ArrayList;
import java.util.List;

public class Company {
    public int id;
    public List<Company> competitors;

    public Company(int id) {
        this.id = id;
        this.competitors = new ArrayList<Company>();
    }

    @Override
    public String toString() {
        List<Integer> competitorsId = new ArrayList<Integer>();
        for (Company competitor : this.competitors) {
            competitorsId.add(competitor.id);
        }
        return "company id=" + String.valueOf(this.id) + " competitors=" + competitorsId;
    }

    public void addCompetitor(Company competitor) {
        if (!this.competitors.contains(competitor)) {
            this.competitors.add(competitor);
        }

    }

    public boolean isCompetitor(Company company) {
        for (Company competitor : this.competitors) {
            if (competitor.id == company.id) {
                return true;
            }
        }
        return false;
    }

}
