# API Key Security Setup

This Micronaut MQTT API now includes API key authentication to secure the endpoints.

## Configuration

API key security is configured in `application.properties`:

```properties
api.security.enabled=true
api.security.api-key=your-secure-api-key-here
api.security.header-name=X-API-Key
```

## Using the API

To make requests to the `/mqtt/publish` endpoint, you must include a valid API key in the request headers:

### Example using cURL

```bash
curl -X POST http://localhost:9090/mqtt/publish \
  -H "Content-Type: application/json" \
  -H "X-API-Key: your-secure-api-key-here" \
  -d '{
    "topic": "test/topic",
    "message": "Hello MQTT"
  }'
```

### Example using JavaScript/Fetch

```javascript
const response = await fetch('http://localhost:9090/mqtt/publish', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'X-API-Key': 'your-secure-api-key-here'
  },
  body: JSON.stringify({
    topic: 'test/topic',
    message: 'Hello MQTT'
  })
});
```

### Example using Python/Requests

```python
import requests

headers = {
    'Content-Type': 'application/json',
    'X-API-Key': 'your-secure-api-key-here'
}

data = {
    'topic': 'test/topic',
    'message': 'Hello MQTT'
}

response = requests.post(
    'http://localhost:9090/mqtt/publish',
    json=data,
    headers=headers
)
```

## Error Responses

If the API key is missing or invalid, you'll receive a 401 Unauthorized response:

```json
Invalid or missing API key. Please provide a valid API key in the 'X-API-Key' header.
```

## Security Notes

- **Production Deployment**: Change the `api.security.api-key` value to a strong, secure key
- **Environment Variables**: Consider using environment variables for the API key:
  ```properties
  api.security.api-key=${API_KEY:default-value}
  ```
- **Custom Header Name**: You can customize the header name via `api.security.header-name`
- **Disable Security**: Set `api.security.enabled=false` to disable API key validation (not recommended for production)

## Health Endpoint

The `/mqtt/health` endpoint is **not** protected by API key validation and can be accessed without authentication.
