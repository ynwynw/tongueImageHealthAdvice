from io import BytesIO
import unittest

from PIL import Image

from app import app


class AiServiceTests(unittest.TestCase):

    def setUp(self):
        self.client = app.test_client()

    def test_health(self):
        response = self.client.get('/health')
        self.assertEqual(response.status_code, 200)

    def test_analyze(self):
        buffer = BytesIO()
        Image.new('RGB', (200, 200), color=(210, 140, 130)).save(buffer, format='JPEG')
        buffer.seek(0)
        response = self.client.post('/analyze', data={'file': (buffer, 'tongue.jpg')}, content_type='multipart/form-data')
        self.assertEqual(response.status_code, 200)
        payload = response.get_json()
        self.assertIn('tongue_color', payload)
        self.assertIn('processed_image_base64', payload)


if __name__ == '__main__':
    unittest.main()
