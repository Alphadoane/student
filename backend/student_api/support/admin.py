from django.contrib import admin
from .models import SupportTicket, TicketMessage

# Support
@admin.register(SupportTicket)
class SupportTicketAdmin(admin.ModelAdmin):
    list_display = ('title', 'user', 'status', 'priority', 'created_at')
    list_filter = ('status', 'priority')

admin.site.register(TicketMessage)
