package com.personaltool.service;

import com.personaltool.model.Recruiter;

public class TemplateService {

    public String personalize(String template, Recruiter recruiter) {
        if (template == null || template.isEmpty()) {
            return "";
        }

        String jobId = recruiter.getJobId();
        String personalizedContent = template.replace("{{name}}", recruiter.getName() != null ? recruiter.getName() : "Team");

        if (jobId != null && !jobId.isBlank()) {
            // Case 1: Job ID / Link is present - Referral Request
            String referralSentence = "Could you please you please provide me the referral\nfor the below job.\n\nJOB ID: " + jobId;
            personalizedContent = personalizedContent.replace("{{job_section}}", referralSentence);
        } else {
            // Case 2: No Job ID - General Inquiry
            personalizedContent = personalizedContent.replace("{{job_section}}", "");
        }

        return personalizedContent.trim();
    }
}
