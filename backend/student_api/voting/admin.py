from django.contrib import admin
from .models import Election, Candidate, Vote

# Voting
admin.site.register(Election)
admin.site.register(Candidate)
admin.site.register(Vote)
