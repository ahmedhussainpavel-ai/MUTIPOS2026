package com.example.hardware

enum class PosAction(val titleBn: String, val titleEn: String, val shortcut: String) {
    NEW_SALE("নতুন বিক্রি (POS)", "New Sale (POS)", "F1"),
    MEDICINE_SEARCH("ঔষধ সার্চ", "Medicine Search", "F2"),
    CUSTOMER_SELECT("কাস্টমার সিলেক্ট", "Customer Select", "F3"),
    HOLD_CART("হোল্ড রাখুন", "Hold Cart", "F4"),
    RESUME_CART("রিসিউম কার্ট", "Resume Cart", "F5"),
    PAYMENT_CHECKOUT("পেমেন্ট ও ক্যাশআউট", "Payment Checkout", "F6"),
    PRINT_RECEIPT("রসিদ প্রিন্ট", "Print Receipt", "F7 / Ctrl+P"),
    SALES_RETURN("বিক্রি ফেরত", "Sales Return", "F8"),
    CLEAR_CANCEL("ক্লিয়ার / বাতিল", "Clear / Cancel", "Esc"),
    SAVE_TRANSACTION("সংরক্ষণ", "Save Transaction", "Ctrl+S"),
    CONFIRM("কনফার্ম", "Confirm", "Enter")
}

data class KeyboardShortcut(
    val keyLabel: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val action: PosAction
)

object KeyboardShortcutRegistry {
    val defaultShortcuts = listOf(
        KeyboardShortcut("F1", "নতুন বিক্রি স্ক্রিনে যান", "Navigate to POS New Sale", PosAction.NEW_SALE),
        KeyboardShortcut("F2", "ঔষধ সার্চ বক্সে ফোকাস করুন", "Focus Medicine Search Bar", PosAction.MEDICINE_SEARCH),
        KeyboardShortcut("F3", "কাস্টমার সেকশনে যান", "Navigate to Customer Section", PosAction.CUSTOMER_SELECT),
        KeyboardShortcut("F4", "চলতি কার্ট হোল্ডে রাখুন", "Hold Current Active Cart", PosAction.HOLD_CART),
        KeyboardShortcut("F5", "হোল্ডকৃত কার্ট রিকভার করুন", "Resume Previously Held Cart", PosAction.RESUME_CART),
        KeyboardShortcut("F6", "পেমেন্ট উইন্ডো ওপেন করুন", "Open Payment Checkout Dialog", PosAction.PAYMENT_CHECKOUT),
        KeyboardShortcut("F7 / Ctrl+P", "ইনভয়েস বা রসিদ প্রিন্ট করুন", "Print Receipt / Invoice", PosAction.PRINT_RECEIPT),
        KeyboardShortcut("F8", "বিক্রি ফেরত স্ক্রিনে যান", "Navigate to Sales Return Screen", PosAction.SALES_RETURN),
        KeyboardShortcut("Esc", "চলতি ফর্ম বা পপআপ ক্লিয়ার করুন", "Clear Active Form / Close Dialog", PosAction.CLEAR_CANCEL),
        KeyboardShortcut("Ctrl+S", "লেনদেন সেভ করুন", "Save Transaction Entry", PosAction.SAVE_TRANSACTION),
        KeyboardShortcut("Enter", "সিলেকশন কনফার্ম করুন", "Confirm Action / Add to Cart", PosAction.CONFIRM)
    )
}
