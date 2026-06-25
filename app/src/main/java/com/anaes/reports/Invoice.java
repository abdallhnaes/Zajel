package com.anaes.reports;

import org.json.JSONException;
import org.json.JSONObject;

public class Invoice {
    public int id;
    public String date;
    public int arrivals;
    public int fuel;
    public int repairs;
    public int driver;
    public int assistant;

    public Invoice(int id, String date, int arrivals, int fuel, int repairs, int driver, int assistant) {
        this.id = id;
        this.date = DateHelper.normalize(date);
        this.arrivals = Math.max(0, arrivals);
        this.fuel = Math.max(0, fuel);
        this.repairs = Math.max(0, repairs);
        this.driver = Math.max(0, driver);
        this.assistant = Math.max(0, assistant);
    }

    public int income() {
        return arrivals * AppConfig.FARE_PER_PASSENGER;
    }

    public int expenses() {
        return fuel + repairs + driver + assistant;
    }

    public int net() {
        return income() - expenses();
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("date", date);
        o.put("arrivals", arrivals);
        o.put("fuel", fuel);
        o.put("repairs", repairs);
        o.put("driver", driver);
        o.put("assistant", assistant);
        return o;
    }

    public static Invoice fromJson(JSONObject o) {
        return new Invoice(
                o.optInt("id", 0),
                o.optString("date", ""),
                o.optInt("arrivals", 0),
                o.optInt("fuel", 0),
                o.optInt("repairs", 0),
                o.optInt("driver", 0),
                o.optInt("assistant", 0)
        );
    }
}
