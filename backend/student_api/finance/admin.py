from django.contrib import admin
from .models import FeeAccount, Invoice, Payment, MpesaConfig, MpesaTransaction

# Finance
admin.site.register(FeeAccount)
admin.site.register(Invoice)
admin.site.register(Payment)


@admin.register(MpesaConfig)
class MpesaConfigAdmin(admin.ModelAdmin):
    list_display = ('business_shortcode', 'environment', 'callback_url')

    def has_add_permission(self, request):
        # Only allow one config record
        return not MpesaConfig.objects.exists()


@admin.register(MpesaTransaction)
class MpesaTransactionAdmin(admin.ModelAdmin):
    list_display = ('phone_number', 'amount', 'account_reference', 'status', 'mpesa_receipt_number', 'created_at')
    list_filter = ('status', 'created_at')
    search_fields = ('phone_number', 'mpesa_receipt_number', 'checkout_request_id')
    readonly_fields = ('merchant_request_id', 'checkout_request_id', 'result_code', 'result_desc', 'mpesa_receipt_number')
