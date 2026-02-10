from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from student_api.voting.models import Election

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def voting_elections(request):
    elections = Election.objects.all()
    from student_api.core.serializers_voting import ElectionSerializer
    serializer = ElectionSerializer(elections, many=True, context={'request': request})
    return Response({"items": serializer.data})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def voting_cast_vote(request, election_id):
    return Response({"status": "Voted"})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def add_candidate(request):
    return Response({"status": "Candidate Added"})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def election_results(request, election_id):
    return Response({"results": []})
