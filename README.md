# Cold Email Automation Tool

A Java-based CLI application to automate personalized cold emails to recruiters with resume attachments.

## 🚀 Getting Started

Follow these steps to set up and run the application.

### 1. Prerequisites
* **Java 17 or higher** installed.
* **Gradle** (included via wrapper `./gradlew`).
* A **Gmail account** with 2-Step Verification enabled.

### 2. Generate Gmail App Password
For security, Gmail requires an "App Password" instead of your regular password:
1. Go to your [Google Account Settings](https://myaccount.google.com/).
2. Navigate to **Security**.
3. Under "How you sign in to Google," select **2-Step Verification**.
4. Scroll to the bottom and select **App Passwords**.
5. Enter a name (e.g., "ColdEmailApp") and copy the **16-character code**.

### 3. Prepare Your Files
* **Resume**: Place your resume in the project root and name it `resume.pdf`.
* **Recruiter List**: Open `input/recruiters.csv` and add the recruiter details.
    * `name`: Recruiter's name.
    * `email`: Recruiter's email address.
    * `job_id`: (Optional) The specific Job ID or Job Link for referral.

### 4. Configuration
You can customize the email subject and delay settings in:
`src/main/resources/application.properties`

### 5. Running the Application
Use the following command in your terminal, replacing the placeholders with your actual Gmail and App Password.

#### Linux / macOS:
```bash
GMAIL_USERNAME="your-email@gmail.com" \
GMAIL_APP_PASSWORD="your-16-char-app-password" \
./gradlew runColdEmailApp
```

#### Windows (PowerShell):
```powershell
$env:GMAIL_USERNAME="your-email@gmail.com"; `
$env:GMAIL_APP_PASSWORD="your-16-char-app-password"; `
./gradlew runColdEmailApp
```

## 📂 Project Structure
* `input/recruiters.csv`: List of recipients.
* `resume.pdf`: Your resume (must be placed here).
* `logs/cold_email_app.log`: Check this file to see success/failure status.
* `src/main/resources/template.txt`: The email message template.

## 🛠 Features
* **Personalization**: Automatically switches between a referral request (if Job ID is present) and a general inquiry.
* **Rate Limiting**: Adds a random delay (5–10s) between emails to prevent spam flags.
* **Retries**: Automatically retries failed emails up to 3 times.
* **Logging**: Detailed logs of every sent and failed email.
