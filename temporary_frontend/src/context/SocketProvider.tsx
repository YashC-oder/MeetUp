import { createContext, useContext, useMemo, type ReactNode } from "react";

const SocketContext = createContext<WebSocket | null>(null);

export const useSocket = () => {
  const context = useContext(SocketContext);
  if (!context) throw new Error("Socket Context not found.");
  return context;
};

export default function SocketProvider({ children }: { children: ReactNode }) {
  const socket = useMemo(() => new WebSocket("ws://localhost:8084/signal"), []);

  return (
    <SocketContext.Provider value={socket}>
      {children}
    </SocketContext.Provider>
  );
}
