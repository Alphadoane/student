"""
Test script for Safaricom Daraja M-Pesa integration
Tests OAuth token generation and STK Push initialization
"""
import os
import sys
import django

# Setup Django environment
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'student_api.settings')
django.setup()

from student_api.finance.mpesa import MpesaClient
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

def test_oauth_token():
    """Test OAuth token generation"""
    print("\n" + "="*50)
    print("Testing M-Pesa OAuth Token Generation")
    print("="*50)
    
    client = MpesaClient()
    print(f"Environment: {client.env}")
    print(f"Base URL: {client.base_url}")
    print(f"Shortcode: {client.shortcode}")
    print(f"Consumer Key: {client.consumer_key[:10]}...")
    
    token = client.get_access_token()
    
    if token:
        print(f"\n[SUCCESS] OAuth token generated")
        print(f"Token (first 20 chars): {token[:20]}...")
        return True
    else:
        print("\n[FAILED] Could not generate OAuth token")
        print("Check your consumer key and secret")
        return False

def test_stk_push():
    """Test STK Push initiation (will send to sandbox test number)"""
    print("\n" + "="*50)
    print("Testing M-Pesa STK Push")
    print("="*50)
    
    # Safaricom sandbox test number
    test_phone = "254708374149"
    test_amount = 10
    
    print(f"Test Phone: {test_phone}")
    print(f"Test Amount: KES {test_amount}")
    
    response = input("\nProceed with STK Push test? (yes/no): ")
    if response.lower() != 'yes':
        print("Skipping STK Push test")
        return None
    
    client = MpesaClient()
    result = client.stk_push(
        phone=test_phone,
        amount=test_amount,
        account_reference="TEST123",
        transaction_desc="Daraja Integration Test"
    )
    
    if result:
        print(f"\n[STK Push Response]:")
        print(f"Response Code: {result.get('ResponseCode')}")
        print(f"Response Description: {result.get('ResponseDescription')}")
        print(f"Merchant Request ID: {result.get('MerchantRequestID')}")
        print(f"Checkout Request ID: {result.get('CheckoutRequestID')}")
        
        if result.get('ResponseCode') == '0':
            print("\n[SUCCESS] STK Push initiated")
            print("\nNote: In sandbox, you won't receive an actual prompt on your phone.")
            print("The callback will be triggered automatically by Safaricom after ~30 seconds.")
            return result.get('CheckoutRequestID')
        else:
            print(f"\n[FAILED] {result.get('ResponseDescription')}")
            return None
    else:
        print("\n[FAILED] No response from STK Push")
        return None

def test_query_transaction(checkout_request_id):
    """Test transaction query"""
    if not checkout_request_id:
        print("\nSkipping query test (no checkout request ID)")
        return
    
    print("\n" + "="*50)
    print("Testing Transaction Query")
    print("="*50)
    
    print("Waiting 10 seconds before querying...")
    import time
    time.sleep(10)
    
    client = MpesaClient()
    result = client.query_transaction(checkout_request_id)
    
    if result:
        print(f"\n[Query Response]:")
        print(f"Response Code: {result.get('ResponseCode')}")
        print(f"Response Description: {result.get('ResponseDescription')}")
        print(f"Result Code: {result.get('ResultCode')}")
        print(f"Result Description: {result.get('ResultDesc')}")
    else:
        print("\n[FAILED] Query failed")

if __name__ == "__main__":
    print("\n" + "="*50)
    print("DARAJA M-PESA INTEGRATION TEST")
    print("="*50)
    
    # Test 1: OAuth Token
    oauth_success = test_oauth_token()
    
    if not oauth_success:
        print("\n[ERROR] Cannot proceed with further tests without valid OAuth token")
        sys.exit(1)
    
    # Test 2: STK Push
    checkout_id = test_stk_push()
    
    # Test 3: Query Transaction (if STK push succeeded)
    if checkout_id:
        test_query_transaction(checkout_id)
    
    print("\n" + "="*50)
    print("TEST COMPLETE")
    print("="*50)
    print("\nNext Steps:")
    print("1. Start ngrok: ngrok http 8000")
    print("2. Update MPESA_CALLBACK_URL in .env with ngrok URL")
    print("3. Restart Django server")
    print("4. Test full payment flow from Android app")
