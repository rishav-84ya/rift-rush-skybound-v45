export { GameRoom41 } from "./server/GameRoom.js";

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname.startsWith("/v41/")) {
      if (url.pathname === "/v41/health")
        return Response.json({ build: 45, binary: true, modes: ["solo","teams"], maxPlayers: 8, defaultHP: 250, protocol: 41, targetHz: 30, physicsHz: 120, test: true });
      const pin = url.pathname.match(/^\/v41\/room\/([0-9]{6})$/);
      if (!pin) return new Response("Invalid room", { status: 404 });
      if (request.headers.get("Upgrade")?.toLowerCase() !== "websocket")
        return new Response("WebSocket only", { status: 426 });
      return env.MATCHES41.get(env.MATCHES41.idFromName(pin[1])).fetch(request);
    }
    return new Response("Unknown endpoint",{status:404});
  }
};
