import React, { createContext, useContext, useState, useEffect, ReactNode } from "react";
import { login as apiLogin, AuthResponse } from "@/lib/api";

interface AuthUser {
  username: string;
  roles: string[];
  token: string;
  expiresAt: number;
}

interface AuthContextType {
  user: AuthUser | null;
  isLoading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  hasRole: (role: string) => boolean;
  hasAnyRole: (roles: string[]) => boolean;
}

const AuthContext = createContext<AuthContextType | null>(null);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const storedUser = localStorage.getItem("user");
    const storedToken = localStorage.getItem("token");
    
    if (storedUser && storedToken) {
      try {
        const parsed = JSON.parse(storedUser);
        // Check if token is expired
        if (parsed.expiresAt && Date.now() / 1000 < parsed.expiresAt) {
          setUser({ ...parsed, token: storedToken });
        } else {
          localStorage.removeItem("user");
          localStorage.removeItem("token");
        }
      } catch {
        localStorage.removeItem("user");
        localStorage.removeItem("token");
      }
    }
    setIsLoading(false);
  }, []);

  const login = async (username: string, password: string) => {
    const response: AuthResponse = await apiLogin(username, password);
    const authUser: AuthUser = {
      username: response.username,
      roles: response.roles,
      token: response.token,
      expiresAt: Date.now() / 1000 + response.expiresAt,
    };
    
    localStorage.setItem("token", response.token);
    localStorage.setItem("user", JSON.stringify(authUser));
    setUser(authUser);
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setUser(null);
  };

  const hasRole = (role: string) => {
    if (user?.roles.includes("admin")) return true;
    return user?.roles.includes(role) ?? false;
  };

  const hasAnyRole = (roles: string[]) => {
    if (user?.roles.includes("admin")) return true;
    return roles.some((role) => user?.roles.includes(role));
  };

  return (
    <AuthContext.Provider value={{ user, isLoading, login, logout, hasRole, hasAnyRole }}>
      {children}
    </AuthContext.Provider>
  );
};
