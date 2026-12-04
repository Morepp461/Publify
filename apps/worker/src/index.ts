export interface Env {
  APP_ENV?: string;
}

const jsonHeaders = { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" };

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") {
      return Response.json({ service: "publify-jobs", status: "ok", environment: env.APP_ENV ?? "unconfigured" }, { headers: jsonHeaders });
    }
    return Response.json({ error: "not_found" }, { status: 404, headers: jsonHeaders });
  }
};
