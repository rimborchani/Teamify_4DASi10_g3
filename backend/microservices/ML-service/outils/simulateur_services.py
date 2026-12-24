"""Faux Profiling (8082) et faux Cours (8085) pour tester le service ML seul.
Données inventées. À ne pas lancer en même temps que les vrais services."""
import json
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

ETUDIANTS = [{"id": f"demo-{i}", "nom": f"Nom{i}", "prenom": f"Etudiant{i}",
              "gpa": 9 + (i * 7) % 11,
              "competences": [{"nom": ["Python", "web", "networking", "machine learning"][i % 4],
                               "niveau": 1 + i % 5}]} for i in range(1, 27)]
COURS = [{"id": 1, "code": "AMS-4", "name": "Architecture microservices", "level": "4ème année"}]


def servir(port, routes):
    class H(BaseHTTPRequestHandler):
        def do_GET(self):
            corps = routes.get(self.path)
            self.send_response(200 if corps else 404)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(json.dumps(corps or {}).encode())

    ThreadingHTTPServer(("127.0.0.1", port), H).serve_forever()


if __name__ == "__main__":
    threading.Thread(target=servir, args=(8085, {"/api/courses": COURS}), daemon=True).start()
    print("Simulateur : classe 4DAS10 (8082), cours (8085). Ctrl+C pour arrêter.")
    servir(8082, {"/api/classes/4DAS10/etudiants": ETUDIANTS})
