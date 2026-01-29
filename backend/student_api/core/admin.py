from django.contrib import admin
from .models import User, Role, UserRole, SystemSettings, Broadcast

# Identity & Access
@admin.register(User)
class UserAdmin(admin.ModelAdmin):
    list_display = ('email', 'first_name', 'last_name', 'is_staff', 'is_superuser', 'is_active')
    search_fields = ('email', 'first_name', 'last_name')
    list_filter = ('is_staff', 'is_superuser', 'is_active')

admin.site.register(Role)
@admin.register(UserRole)
class UserRoleAdmin(admin.ModelAdmin):
    list_display = ('user', 'role')

# System
admin.site.register(SystemSettings)
admin.site.register(Broadcast)
