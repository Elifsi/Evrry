#!/usr/bin/env bash
# Evrry Super App: Automated Screenshot Capture Script for Business Brief
# Elifsi Technologies Private Limited
set -e

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/screenshots"
mkdir -p "$DIR"

echo "=== Evrry Business Brief Screenshot Capture ==="
echo "Checking connected devices via ADB..."
adb devices -l

# Ensure device is connected
DEVICE_COUNT=$(adb devices | grep -v "List of devices" | grep -v "^$" | wc -l)
if [ "$DEVICE_COUNT" -eq 0 ]; then
    echo "ERROR: No Android device detected. Please connect your phone via USB and enable USB debugging."
    exit 1
fi

echo "Enabling Android Demo Mode for clean status bar (09:41, 100% battery, no notifications)..."
adb shell settings put global sysui_demo_allowed 1
adb shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
adb shell am broadcast -a com.android.systemui.demo -e command network -e mobile show -e datatype lte -e level 4
adb shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false

echo ""
echo "Capture Instructions:"
echo "Navigate to each recommended screen on your phone, then press ENTER to capture."
echo ""

capture_screen() {
    local filename="$1"
    local desc="$2"
    echo ">>> Navigate to: $desc"
    read -p "Press [ENTER] when ready to capture $filename (or 's' to skip): " ans
    if [ "$ans" != "s" ]; then
        adb exec-out screencap -p > "$DIR/$filename"
        echo "✓ Saved $DIR/$filename"
    else
        echo "- Skipped $filename"
    fi
    echo ""
}

# Priority A: Essential Screens
echo "--- PRIORITY A: ESSENTIAL SCREENS (8) ---"
capture_screen "01-home-screen.png" "Home Screen (Grab 2-column feed with Food, Mart & Ellie AI)"
capture_screen "02-ai-concierge.png" "Ellie AI Concierge (Dedicated conversational ordering screen)"
capture_screen "03-food-discovery.png" "Food Delivery Home (Cuisines, filters, restaurant list)"
capture_screen "04-restaurant-menu.png" "Restaurant Detail & Menu (Dishes, NPR pricing, customization)"
capture_screen "05-grocery-mart-home.png" "Grocery Express Mart Home (Blinkit 2x3 collage & 10-15 min banner)"
capture_screen "06-grocery-catalog-subpage.png" "Grocery Category Sub-Page (Dual-pane category sidebar + product grid)"
capture_screen "07-cart-checkout.png" "Cart & Checkout (Delivery address, bill breakdown in NPR, payment)"
capture_screen "08-order-live-tracking.png" "Order Live Details & Tracking (GPS map, courier info, handoff PIN)"

# Priority B: Supporting Screens
echo "--- PRIORITY B: SUPPORTING SCREENS (6) ---"
capture_screen "09-loyalty-rewards.png" "Rewards & Loyalty (Japanese stamp cards & daily coins)"
capture_screen "10-order-success.png" "Order Success (Confirmation checkmark & order ID)"
capture_screen "11-courier-chat.png" "Courier Chat Room (1:1 chat with embedded order card)"
capture_screen "12-order-activity.png" "Activity Screen (Order history & 1-tap reorder)"
capture_screen "13-phone-auth.png" "Phone Login (+977 number input & OTP channel)"
capture_screen "14-payment-methods.png" "Payment Methods (eSewa, Khalti, NepalPay QR, COD)"

echo "Exiting Android Demo Mode..."
adb shell am broadcast -a com.android.systemui.demo -e command exit
echo "=== Screenshot Capture Completed! Files saved in: $DIR ==="
