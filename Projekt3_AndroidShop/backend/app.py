"""Prosty serwer REST API do ćwiczeń z Androidem."""
from flask import Flask, jsonify

app = Flask(__name__)

# Dane trzymamy w pamięci, aby nie komplikować pierwszych zajęć z backendu.
PRODUCTS = [
    {"id": "p1", "name": "Klawiatura", "description": "Klawiatura mechaniczna USB.", "priceGrosze": 15999},
    {"id": "p2", "name": "Mysz", "description": "Bezprzewodowa mysz optyczna.", "priceGrosze": 7999},
    {"id": "p3", "name": "Monitor", "description": "Monitor 24 cale, Full HD.", "priceGrosze": 54900},
    {"id": "p4", "name": "Słuchawki", "description": "Słuchawki z mikrofonem.", "priceGrosze": 12900},
    {"id": "p5", "name": "Kamera", "description": "Kamera internetowa USB.", "priceGrosze": 9900},
]

@app.get("/")
def home():
    """Prosty test działania serwera."""
    return jsonify(status="ok", endpoints=["/api/products", "/api/products/<id>"])

@app.get("/api/products")
def get_products():
    """GET zwraca tablicę JSON i kod HTTP 200."""
    return jsonify(PRODUCTS)

@app.get("/api/products/<product_id>")
def get_product(product_id):
    """Parametr ścieżki pozwala pobrać jeden produkt."""
    product = next((p for p in PRODUCTS if p["id"] == product_id), None)
    if product is None:
        return jsonify(error="Nie znaleziono produktu"), 404
    return jsonify(product)

if __name__ == "__main__":
    # Wystarczy do emulatora. Nie wystawiaj serwera deweloperskiego do Internetu.
    app.run(host="127.0.0.1", port=5000, debug=False)
