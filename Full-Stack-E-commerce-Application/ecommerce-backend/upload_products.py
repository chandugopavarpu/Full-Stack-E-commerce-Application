import requests

# Step 1: Login to get the JWT token
login_url = "http://localhost:8080/api/auth/login"
credentials = {
    "email": "test@gmail.com",
    "password": "123456"
}
login_headers = {
    "Content-Type": "application/json",
    "Accept": "application/json"
}

print("Logging in...")

login_response = requests.post(login_url, json=credentials, headers=login_headers)

if login_response.status_code != 200:
    print("❌ Login failed")
    print(login_response.status_code, login_response.text)
    exit()

token_str = login_response.text.strip()  # e.g., "Bearer eyJhbGciOiJIUzI1NiJ9..."
if token_str.lower().startswith("bearer "):
    token = token_str[7:]  # remove "Bearer " prefix
else:
    print("❌ Unexpected token format:", token_str)
    exit()

headers = {"Authorization": f"Bearer {token}"}

# Step 2: Product data
product_data = [
    {
        "name": "Puma Running Shoes",
        "description": "Comfortable and stylish running shoes",
        "price": 4500.00,
        "category": "Footwear",
        "brand": "Puma",
        "stockQuantity": 30,
        "isAvailable": True,
        "image_path": "images/puma.jpg"
    },
    {
        "name": "Sony Headphones",
        "description": "Noise cancelling over-ear headphones",
        "price": 8000.00,
        "category": "Electronics",
        "brand": "Sony",
        "stockQuantity": 20,
        "isAvailable": True,
        "image_path": "images/sony.jpg"
    },
    {
        "name": "Dell Monitor",
        "description": "24-inch Full HD Monitor",
        "price": 12000.00,
        "category": "Computers",
        "brand": "Dell",
        "stockQuantity": 10,
        "isAvailable": True,
        "image_path": "images/dell.jpg"
    }
]

# Step 3: Upload each product
upload_url = "http://localhost:8080/api/products/add"

for product in product_data:
    try:
        with open(product["image_path"], "rb") as img_file:
            files = {
                "image": img_file
            }
            data = {
                "name": product["name"],
                "description": product["description"],
                "price": product["price"],
                "category": product["category"],
                "brand": product["brand"],
                "stockQuantity": product["stockQuantity"],
                "isAvailable": str(product["isAvailable"]).lower()
            }
            response = requests.post(upload_url, headers=headers, files=files, data=data)

        if response.status_code == 200:
            print(f"✅ Uploaded: {product['name']}")
        else:
            print(f"❌ Failed to upload: {product['name']}")
            print("Status code:", response.status_code)
            print("Response:", response.text)
    except FileNotFoundError:
        print(f"❌ Image not found: {product['image_path']}")
    except Exception as e:
        print(f"❌ Unexpected error during upload of {product['name']}: {e}")
