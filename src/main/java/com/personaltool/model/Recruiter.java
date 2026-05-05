package com.personaltool.model;

import com.opencsv.bean.CsvBindByName;

public class Recruiter {

    @CsvBindByName(column = "name")
    private String name;

    @CsvBindByName(column = "email")
    private String email;

    @CsvBindByName(column = "job_id", required = false)
    private String jobId;

    public Recruiter() {}

    public Recruiter(String name, String email, String jobId) {
        this.name = name;
        this.email = email;
        this.jobId = jobId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    @Override
    public String toString() {
        return "Recruiter{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", jobId='" + jobId + '\'' +
                '}';
    }
}
