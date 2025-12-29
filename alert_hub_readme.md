# 🚨 AlertHub – Smart Notification & Evaluation Platform

AlertHub is a **microservices‑based monitoring and notification system** designed to help **project managers** track developer activity across task management platforms such as **GitHub, Jira, and ClickUp**.

The system continuously scans platform data, evaluates metrics and conditions, and automatically sends **Email / SMS notifications** when predefined rules are met. It also provides **evaluation insights** about developers’ workload and performance.

---

## 🧠 Key Features

- 🔄 Automated & manual data scanning (GitHub / Jira / ClickUp)
- 📊 Configurable **metrics** and **logical conditions** (AND / OR)
- ⏱️ Scheduled job execution (every 30 minutes)
- 📩 Notifications via **Email** and **SMS** (Kafka‑based)
- 🔐 Role‑based security & permissions
- 📈 Developer evaluation & workload insights
- 🪵 Centralized logging (MongoDB)
- 📘 Swagger (OpenAPI) documentation for all services

---

## 🧩 System Architecture

AlertHub is built using **10 independent microservices** communicating via **Kafka**.

### Microservices

1. **Loader Service** – Reads and ingests platform data files
2. **Security Service** – User management & permissions
3. **Action Service** – Defines actions & conditions
4. **Metric Service** – Defines measurable rules
5. **Scheduler Service** – Triggers actions periodically
6. **Processor Service** – Evaluates conditions & produces notifications
7. **Sender Email Service** – Sends email notifications
8. **Sender SMS Service** – Sends SMS notifications
9. **Evaluation Service** – Developer insights & statistics
10. **Logger Service** – Centralized logging (MongoDB)

---

## 🔁 Data Flow Overview

1. Loader scans the latest platform files and stores normalized data in MySQL
2. Scheduler checks enabled actions every 30 minutes
3. Actions are pushed to Kafka job queue
4. Processor evaluates conditions against metrics
5. If conditions are met → Kafka notification topic (Email / SMS)
6. Sender services deliver notifications
7. Logger service stores logs in MongoDB

---

## 📂 Data Providers

Supported platforms:
- **GitHub**
- **Jira**
- **ClickUp**

### Data Structure
```
data/
 ├── github/
 │   └── github_yyyy_mm_ddThh_mm_ss
 ├── jira/
 │   └── jira_yyyy_mm_ddThh_mm_ss
 └── clickup/
     └── clickup_yyyy_mm_ddThh_mm_ss
```

- Latest timestamped file is always processed
- Null numeric values are treated as **0**
- DB timestamp = scan time

---

## 🗄️ Databases

### MySQL
Tables:
- users / roles / user_roles
- platform_information
- metric
- action

### MongoDB
- logs collection (centralized logs)

---

## 🔐 Security & Permissions

All users have **read access**.

Additional permissions include:
- Create / Update / Delete Actions
- Create / Update / Delete Metrics
- Trigger Scan
- Trigger Process
- Trigger Evaluation

### Admin Capabilities
- Create / delete users
- Grant / revoke permissions

---

## 📊 Metrics

Metrics define **what to measure**.

Example:
> If **10 bugs** appear in the last **12 hours** → condition is met

Attributes:
- label (enum)
- threshold
- time frame (1–24 hours)

---

## ⚙️ Actions & Conditions

Actions define **what to do when conditions are met**.

- Type: `EMAIL` or `SMS`
- Schedule: day + time (or ALL days)
- Conditions: matrix of metric IDs

### Condition Logic Example
```
[[1, 2], [3]]
```
- (Metric 1 AND Metric 2) OR (Metric 3)

---

## 📈 Evaluation Service

Provides insights for managers:

- Developer with most occurrences of a label
- Label aggregation per developer
- Total tasks per developer

Results are automatically sent via **Email notifications**.

---

## 🪵 Logging

- SLF4J used across all services
- Logs sent asynchronously to Logger Service
- Stored in MongoDB

Logged events include:
- Kafka message production
- Email / SMS success or failure

---

## 🧪 Testing & Quality

Each microservice includes:
- ✅ Service‑layer tests
- ⚠️ Centralized exception handling
- 📘 Swagger (OpenAPI) documentation

---

## 🚀 Deployment (Coming Next)

Deployment will be done using:
- Docker
- Docker Hub
- Minikube (Kubernetes)

Steps include:
- Docker image creation
- Kubernetes deployments & services
- Ingress (if needed)

> ⚠️ **Deployment section intentionally left for future completion**

---

## 🛠️ Tech Stack

- **Backend:** Java, Spring Boot
- **Messaging:** Apache Kafka
- **Databases:** MySQL, MongoDB
- **Security:** Spring Security
- **Docs:** Swagger / OpenAPI
- **Deployment:** Docker, Minikube

---

## 👨‍💻 Authors

Developed as part of the **MST Microservices Project**.

---

## 📎 Repository

🔗 https://github.com/teamMST/MST_AlertHub

---

> This project demonstrates real‑world **event‑driven microservices**, **Kafka‑based communication**, and **secure distributed system design**.

