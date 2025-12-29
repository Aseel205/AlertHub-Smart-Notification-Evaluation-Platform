import axios from "axios";

const AUTH_URL = "http://localhost:8082";
const API_URL = "http://localhost:8081";

const api = axios.create({
  baseURL: API_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

const authApi = axios.create({
  baseURL: AUTH_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Add auth token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle auth errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("token");
      localStorage.removeItem("user");
      window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

// Auth
export const login = async (username: string, password: string) => {
  const response = await authApi.post("/auth/login", { username, password });
  return response.data;
};

// User
export const getMe = async () => {
  const response = await api.get("/users/me");
  return response.data;
};

export const triggerScan = async () => {
  const response = await api.post("/users/scan");
  return response.data;
};

// Actions
export const getActions = async () => {
  const response = await api.get("/users/actions");
  return response.data;
};

export const getAction = async (id: string) => {
  const response = await api.get(`/users/actions/${id}`);
  return response.data;
};

export const createAction = async (action: CreateActionPayload) => {
  const response = await api.post("/users/actions", action);
  return response.data;
};

export const updateAction = async (id: string, action: UpdateActionPayload) => {
  const response = await api.put(`/users/actions/${id}`, action);
  return response.data;
};

export const deleteAction = async (id: string) => {
  const response = await api.delete(`/users/actions/${id}`);
  return response.data;
};

export const enableAction = async (id: string) => {
  const response = await api.put(`/users/actions/${id}/enable`);
  return response.data;
};

export const disableAction = async (id: string) => {
  const response = await api.put(`/users/actions/${id}/disable`);
  return response.data;
};

// Metrics
export const getMetrics = async (): Promise<Metric[]> => {
  const res = await api.get("/users/metrics");
  return res.data;
};


export const getMetric = async (id: string) => {
  const response = await api.get(`/users/metrics/${id}`);
  return response.data;
};

export const createMetric = async (metric: CreateMetricPayload) => {
  const response = await api.post("/users/metrics", metric);
  return response.data;
};

export const updateMetric = async (id: string, metric: UpdateMetricPayload) => {
  const response = await api.put(`/users/metrics/${id}`, metric);
  return response.data;
};

export const deleteMetric = async (id: string) => {
  const response = await api.delete(`/users/metrics/${id}`);
  return response.data;
};

// Evaluation
export const getMostLabel = async (label: string, since: number) => {
  const res = await api.get("/users/evaluation/most-label", {
    params: {
      label: label.toLowerCase(), // backend expects lowercase (bug, documentation, etc.)
      since,
    },
  });

  return res.data.value;
};


export const getTaskAmount = async (developerId: string, since: number) => {
  const response = await api.get(`/users/evaluation/developer/${developerId}/task-amount`, {
    params: { since },
  });
  return response.data.value;
};

export const getProductivity = async (developerId: string, since: number) => {
  const response = await api.get(`/users/evaluation/developer/${developerId}/productivity`, {
    params: { since },
  });
  return response.data.value;
};

// Types
export interface User {
  id: number;
  username: string;
  email: string;
  phone?: string;
  roles: string[];
}

export interface AuthResponse {
  token: string;
  username: string;
  roles: string[];
  expiresAt: number;
}

export interface Action {
  id: string;
  userId: number;
  name: string;
  createDate: string;
  condition: number[][];
  to: string;
  actionType: "sms" | "email";
  runOnTime: string;
  runOnDay: string;
  message: string;
  isEnabled: boolean;
  isDeleted: boolean;
  lastUpdate?: string;
  lastRun?: string;
}

export interface Metric {
  id: string;
  userId: number;
  name: string;
  label: string;
  threshold: number;
  timeFrameHours: number;
}

export interface CreateActionPayload {
  name: string;
  condition: number[][];
  to: string;
  actionType: "SMS" | "EMAIL";
  runOnTime: string;
  runOnDay: string;
  message: string;
}

export interface UpdateActionPayload extends Partial<CreateActionPayload> {}

export interface CreateMetricPayload {
  name: string;
  label: string;
  threshold: number;
  timeFrameHours: number;
}

export interface UpdateMetricPayload extends Partial<CreateMetricPayload> {}

export const LABELS = [
  "bug",
  "documentation",
  "duplicate",
  "enhancement",
  "good_first_issue",
  "help_wanted",
  "invalid",
  "question",
  "wontfix",
] as const;

export const DAYS = ["All", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"] as const;
