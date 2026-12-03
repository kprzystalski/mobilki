import unittest
from app import app

class ApiTests(unittest.TestCase):
    def setUp(self):
        self.client = app.test_client()

    def test_health(self):
        self.assertEqual(self.client.get("/").json["status"], "ok")

    def test_catalog(self):
        response = self.client.get("/api/products")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.json), 5)
        for p in response.json:
            self.assertEqual(set(p), {"id", "name", "description", "priceGrosze"})
            self.assertIsInstance(p["priceGrosze"], int)

    def test_product(self):
        response = self.client.get("/api/products/p1")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json["id"], "p1")

    def test_not_found(self):
        self.assertEqual(self.client.get("/api/products/unknown").status_code, 404)

if __name__ == "__main__":
    unittest.main()
